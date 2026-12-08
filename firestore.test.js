const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_learner_01";
const BOB_UID = "bob_learner_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("decks").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cards").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("lessons").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sentences").get());
});

test("UserProfile: owner create, partial updates, and security denials", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Minh Anh",
      dailyGoal: 20,
      ttsRate: 0.9,
      autoSpeakOnFlip: true,
      showPinyinOnFront: false,
      streakDays: 0,
      lastStudyDate: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Preferences partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      ttsRate: 0.7,
      autoSpeakOnFlip: false,
      dailyGoal: 30,
      updatedAt: pastDate(1000),
    })
  );

  // Streak partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      streakDays: 3,
      lastStudyDate: "2026-12-07",
      updatedAt: pastDate(500),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(200),
      updatedAt: pastDate(200),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoal: 25,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject cross-user read/write & collection listing
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());
});

test("VocabDeck & Flashcard: CRUD, SRS updates, batch create, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);

  // Orphan flashcard without existing deck must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_orphan").set({
      userId: ALICE_UID,
      deckId: "missing_deck",
      hanzi: "你好",
      pinyin: "nǐ hǎo",
      meaning: "Xin chào",
      exampleHanzi: "",
      exampleMeaning: "",
      notes: "",
      srsRepetitions: 0,
      srsIntervalDays: 0,
      srsEaseFactor: 2.5,
      nextReviewAtMillis: Date.now(),
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Atomic batch create of deck + card succeeds (existsAfter)
  const batch = aliceDb.batch();
  const deckRef = aliceDb.collection("users").doc(ALICE_UID).collection("decks").doc("deck_hsk1");
  const cardRef = aliceDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_01");
  batch.set(deckRef, {
    userId: ALICE_UID,
    title: "HSK 1 Giao tiếp",
    description: "Từ vựng cơ bản hằng ngày",
    category: "HSK 1",
    accentKey: "cinnabar",
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(cardRef, {
    userId: ALICE_UID,
    deckId: "deck_hsk1",
    hanzi: "你好",
    pinyin: "nǐ hǎo",
    meaning: "Xin chào",
    exampleHanzi: "你好，很高兴认识你。",
    exampleMeaning: "Xin chào, rất vui được làm quen với bạn.",
    notes: "Biến điệu thanh 3",
    srsRepetitions: 0,
    srsIntervalDays: 0,
    srsEaseFactor: 2.5,
    nextReviewAtMillis: Date.now(),
    createdAt: ts,
    updatedAt: ts,
  });
  await assertSucceeds(batch.commit());

  // Listing subcollections succeeds for owner, fails for Bob
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("decks").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("cards").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("decks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cards").get());

  // Edit deck succeeds
  await assertSucceeds(
    deckRef.update({
      title: "HSK 1 Chào hỏi",
      accentKey: "jade",
      updatedAt: pastDate(1000),
    })
  );

  // Edit card content succeeds
  await assertSucceeds(
    cardRef.update({
      meaning: "Xin chào (lịch sự)",
      notes: "Hai thanh 3 đi liền nhau đọc thành thanh 2 + thanh 3",
      updatedAt: pastDate(1000),
    })
  );

  // SRS review update succeeds
  await assertSucceeds(
    cardRef.update({
      srsRepetitions: 1,
      srsIntervalDays: 1,
      srsEaseFactor: 2.5,
      nextReviewAtMillis: Date.now() + 86400000,
      lastReviewedAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject invalid ease factor (< 1.3) or @DocumentId 'id' key injection
  await assertFails(
    cardRef.update({
      srsEaseFactor: 0.5,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("decks").doc("deck_bad").set({
      id: "deck_bad",
      userId: ALICE_UID,
      title: "Bad Deck",
      description: "",
      category: "HSK",
      accentKey: "cinnabar",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject cross-user delete
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cards").doc("card_01").delete());
  await assertSucceeds(cardRef.delete());
});

test("TopicLesson & LessonSentence: CRUD, reorder, parent validation, and isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);

  const lessonRef = aliceDb.collection("users").doc(ALICE_UID).collection("lessons").doc("lesson_01");
  const sentenceRef = aliceDb.collection("users").doc(ALICE_UID).collection("sentences").doc("sent_01");

  // Orphan sentence must fail
  await assertFails(
    sentenceRef.set({
      userId: ALICE_UID,
      lessonId: "nonexistent_lesson",
      orderIndex: 0,
      speaker: "A",
      hanzi: "请问，洗手间在哪里？",
      pinyin: "Qǐngwèn, xǐshǒujiān zài nǎlǐ?",
      meaning: "Xin hỏi nhà vệ sinh ở đâu?",
      note: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Create lesson & sentence
  await assertSucceeds(
    lessonRef.set({
      userId: ALICE_UID,
      title: "Gọi món tại quán ăn",
      topic: "Ẩm thực",
      level: "HSK 1",
      summary: "Các mẫu câu gọi món và thanh toán cơ bản",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    sentenceRef.set({
      userId: ALICE_UID,
      lessonId: "lesson_01",
      orderIndex: 0,
      speaker: "Khách",
      hanzi: "服务员，请给我菜单。",
      pinyin: "Fúwùyuán, qǐng gěi wǒ càidān.",
      meaning: "Phục vụ ơi, cho tôi xin thực đơn.",
      note: "Dùng 请 để lịch sự hơn",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reorder update succeeds
  await assertSucceeds(
    sentenceRef.update({
      orderIndex: 2,
      updatedAt: pastDate(500),
    })
  );

  // Mutating immutable lessonId must fail
  await assertFails(
    sentenceRef.update({
      lessonId: "lesson_02",
      updatedAt: pastDate(500),
    })
  );

  // Cross-user access fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("lessons").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sentences").get());
});
