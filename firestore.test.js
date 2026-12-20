const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write private collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(unauth.collection("error_reports").get());
  await assertFails(unauth.collection("audit_logs").get());
  await assertFails(
    unauth.collection("error_reports").doc("rep_1").set({
      userId: ALICE_UID,
      questionText: "Soru",
      answerSnippet: "Cevap",
      reason: "Hatalı bilgi var",
      status: "OPEN",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile: owner create, partial update, cross-user denial, future timestamp denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ayşe",
      email: "ayse@example.com",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Mehmet",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Ayşe Yılmaz",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hack", updatedAt: new Date(Date.now() - 500) }));

  // Unexpected ghost field / role escalation denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Bookmarks: owner CRUD & list succeed, cross-user & extra id field denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("VERSE_94_5").set({
      userId: ALICE_UID,
      itemType: "VERSE",
      refKey: "94_5",
      title: "İnşirâh Suresi, 5. ayet",
      subtitle: "Diyanet Meali",
      bodyPreview: "Şüphesiz, zorlukla beraber bir kolaylık vardır.",
      arabicText: "فَاِنَّ مَعَ الْعُسْرِ يُسْرًا",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject @DocumentId `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("VERSE_1_1").set({
      id: "VERSE_1_1",
      userId: ALICE_UID,
      itemType: "VERSE",
      refKey: "1_1",
      title: "Fatiha",
      subtitle: "Diyanet",
      bodyPreview: "Besmele",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("VERSE_94_5").delete());
});

test("Error reports: user creates OPEN report only; admin moderates; unverified email spoof denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_1", {
    email: "gskuzenlergs@gmail.com",
    email_verified: false,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "Gskuzenlergs@gmail.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("error_reports").doc("rep_1").set({
      userId: ALICE_UID,
      questionText: "Dövme günah mı?",
      answerSnippet: "Kısa özet metin",
      reason: "Hadis numarası kontrol edilmeli.",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner filtered query succeeds; unfiltered query fails
  await assertSucceeds(aliceDb.collection("error_reports").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("error_reports").get());

  // Owner cannot self-resolve report
  await assertFails(
    aliceDb.collection("error_reports").doc("rep_1").update({
      status: "RESOLVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Email spoofing with email_verified=false MUST FAIL
  await assertFails(spoofDb.collection("error_reports").get());

  // Verified admin can list and update status
  await assertSucceeds(adminDb.collection("error_reports").get());
  await assertSucceeds(
    adminDb.collection("error_reports").doc("rep_1").update({
      status: "REVIEWED",
      adminNote: "Editör incelemesine alındı.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Curated sources & audit logs: admin-only writes, audit logs immutable", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "gskuzenlergs@gmail.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(
    aliceDb.collection("curated_sources").doc("src_1").set({
      authorUid: ALICE_UID,
      sourceType: "HADITH",
      title: "Fake Source",
      sourceBook: "Book",
      reference: "1",
      turkishText: "Unauthorized",
      licenseInfo: "None",
      verified: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("curated_sources").doc("src_1").set({
      authorUid: ADMIN_UID,
      sourceType: "HADITH",
      title: "Niyet Hadisi",
      sourceBook: "Sahih-i Buhari",
      reference: "Bed'ü'l-Vahy, 1",
      turkishText: "Ameller niyetlere göredir.",
      licenseInfo: "Doğrulanmış Kayıt",
      verified: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Signed-in user can query verified curated sources only
  await assertSucceeds(aliceDb.collection("curated_sources").where("verified", "==", true).get());
  await assertFails(aliceDb.collection("curated_sources").get());

  // Audit log append-only
  await assertSucceeds(
    adminDb.collection("audit_logs").doc("log_1").set({
      actorUid: ADMIN_UID,
      action: "ADD_SOURCE",
      targetPath: "curated_sources/src_1",
      summary: "Yeni kaynak eklendi",
      createdAt: now,
    })
  );
  await assertFails(
    adminDb.collection("audit_logs").doc("log_1").update({ summary: "Tampered" })
  );
  await assertFails(adminDb.collection("audit_logs").doc("log_1").delete());
});
