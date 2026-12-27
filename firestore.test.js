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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read catalog or write user records", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("questions").get());
  await assertFails(unauthDb.collection("taxonomy_subjects").get());
  await assertFails(unauthDb.collection("metadata").doc("app_stats").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated users can read catalog collections but cannot write to them", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("metadata").doc("app_stats").set({
      totalQuestions: 100,
      sections: ["upsc"],
      papers: ["GS Paper 1"],
      examYears: [2024, 2023],
    });
    await adminDb.collection("taxonomy_subjects").doc("polity").set({
      subjectSlug: "polity",
      subjectName: "Indian Polity",
      sections: ["upsc"],
      totalQuestions: 50,
      pyqCount: 10,
      topicCount: 1,
      topics: [{ topicSlug: "preamble", topicName: "Preamble", questionCount: 50, pyqCount: 10 }],
    });
    await adminDb.collection("questions").doc("q_1").set({
      question: "Consider the following statements...",
      options: ["1 only", "2 only", "Both", "None"],
      answerIndex: 2,
      subjectSlug: "polity",
      topicSlug: "preamble",
      section: "upsc",
      isPyq: true,
      examYear: 2024,
      questionIndex: 1,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("metadata").doc("app_stats").get());
  await assertFails(aliceDb.collection("metadata").get());
  await assertSucceeds(aliceDb.collection("taxonomy_subjects").get());
  await assertSucceeds(
    aliceDb.collection("questions")
      .where("subjectSlug", "==", "polity")
      .where("topicSlug", "==", "preamble")
      .orderBy("questionIndex", "asc")
      .limit(11)
      .get()
  );
  await assertFails(
    aliceDb.collection("questions").doc("q_hacked").set({ question: "Injected" })
  );
  await assertFails(
    aliceDb.collection("taxonomy_subjects").doc("hack").set({ subjectSlug: "hack" })
  );
});

test("User profile enforces owner isolation, strict keys, and immutable createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Aspirant",
      email: "alice@example.com",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future Alice",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject immutable createdAt edit
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice UPSC",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Attempts subcollection is owner-scoped and immutable", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1").set({
      userId: ALICE_UID,
      subjectSlug: "polity",
      topicSlug: "preamble",
      topicName: "Preamble",
      totalQuestions: 10,
      correctCount: 7,
      wrongCount: 2,
      skippedCount: 1,
      score: 12.68,
      maxScore: 20.0,
      pyqSet: false,
      negativeMarking: true,
      createdAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").orderBy("createdAt", "desc").limit(10).get()
  );

  // Cannot mutate scorecard
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_1").update({ score: 20.0 })
  );

  // Cross-user denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("attempts").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("attempts").doc("att_2").set({
      userId: BOB_UID,
      subjectSlug: "polity",
      topicSlug: "preamble",
      topicName: "Preamble",
      totalQuestions: 10,
      correctCount: 10,
      wrongCount: 0,
      skippedCount: 0,
      score: 20.0,
      maxScore: 20.0,
      createdAt: past,
    })
  );
});

test("Bookmarks/mistakes subcollection validates schema and blocks cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("q_1").set({
      userId: ALICE_UID,
      questionId: "q_1",
      type: "bookmark",
      question: "Which article deals with equality?",
      options: ["Art 14", "Art 15", "Art 16", "Art 17"],
      answer: "Art 14",
      answerIndex: 0,
      answerLetter: "A",
      explanation: "Article 14 guarantees equality before law.",
      subjectSlug: "polity",
      subjectName: "Indian Polity",
      topicSlug: "fundamental-rights",
      topicName: "Fundamental Rights",
      section: "upsc",
      pyq: true,
      examYear: 2023,
      paper: "GS Paper 1",
      questionFormat: "single-correct",
      hasExplanation: true,
      hasImage: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid partial type update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("q_1").update({
      type: "mistake",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid type rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("q_1").update({
      type: "invalid_type",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject @DocumentId "id" key inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("q_2").set({
      id: "q_2",
      userId: ALICE_UID,
      questionId: "q_2",
      type: "bookmark",
      question: "Test?",
      options: ["A", "B", "C", "D"],
      answerIndex: 0,
      subjectSlug: "polity",
      subjectName: "Polity",
      topicSlug: "preamble",
      topicName: "Preamble",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("q_1").delete());
});
