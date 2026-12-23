const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_01";
const BOB_UID = "bob_uid_02";
const CAROL_UID = "carol_uid_03";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function sampleAvatar() {
  return {
    skinToneIndex: 3,
    hairStyleIndex: 2,
    hairColorIndex: 7,
    eyeStyleIndex: 1,
    eyeColorIndex: 3,
    mouthStyleIndex: 0,
    glassesStyleIndex: 1,
    earringStyleIndex: 2,
    outfitStyleIndex: 1,
    outfitColorIndex: 4,
    prideBadgeIndex: 1,
    bgStyleIndex: 2,
    auraIndex: 3,
  };
}

function sampleProfile(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Valeria",
    pronouns: "ella/elle",
    identityTags: ["Queer", "Arte", "Música"],
    bio: "Amante del diseño, los colores y las charlas auténticas.",
    city: "CDMX",
    lookingFor: "COMUNIDAD",
    discoverable: true,
    avatar: sampleAvatar(),
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function samplePost(authorId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    authorId,
    authorName: "Valeria",
    authorPronouns: "ella/elle",
    authorAvatar: sampleAvatar(),
    body: "¡Hola Prisma! Feliz de estrenar mi avatar hoy.",
    topic: "PRESENTACION",
    published: true,
    heartCount: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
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
  await assertFails(
    unauthDb.collection("profiles").where("discoverable", "==", true).get()
  );
  await assertFails(
    unauthDb.collection("profiles").doc(ALICE_UID).set(sampleProfile(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("posts").where("published", "==", true).get()
  );
  await assertFails(
    unauthDb.collection("chats").where("memberUids", "array-contains", ALICE_UID).get()
  );
});

test("Profiles: owner creates, updates partially, and discoverable query aligns with rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).set(sampleProfile(ALICE_UID))
  );

  // Partial update preserving createdAt and userId
  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).update({
      bio: "Nueva bio vibrante y creativa",
      pronouns: "elle/ella",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / @DocumentId 'id'
  await assertFails(
    bobDb.collection("profiles").doc(BOB_UID).set({
      ...sampleProfile(BOB_UID),
      id: BOB_UID,
    })
  );

  // Reject cross-user edit
  await assertFails(
    bobDb.collection("profiles").doc(ALICE_UID).update({
      bio: "Intento no autorizado",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("profiles").doc(BOB_UID).set(
      sampleProfile(BOB_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Aligned discoverable query succeeds; unfiltered query fails
  await assertSucceeds(
    bobDb.collection("profiles").where("discoverable", "==", true).get()
  );
  await assertFails(bobDb.collection("profiles").get());

  // Non-discoverable profile cannot be read by others
  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).update({
      discoverable: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("profiles").doc(ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("profiles").doc(ALICE_UID).get());
});

test("Private user settings and connections are strictly owner-isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      blockedUids: [CAROL_UID],
      guidelinesAccepted: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("connections")
      .doc(BOB_UID)
      .set({
        targetUserId: BOB_UID,
        targetName: "Mateo",
        note: "Gran avatar!",
        createdAt: now,
      })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("connections").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("connections").get()
  );
});

test("Community posts: published queries, atomic heart toggle, and author-only edit/delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set(samplePost(ALICE_UID))
  );

  // Reject creating a post with spoofed heartCount
  await assertFails(
    aliceDb.collection("posts").doc("post_2").set(samplePost(ALICE_UID, { heartCount: 99 }))
  );

  // Aligned query succeeds; unfiltered query fails
  await assertSucceeds(
    bobDb.collection("posts").where("published", "==", true).get()
  );
  await assertFails(bobDb.collection("posts").get());

  // Bob can heart +1 but cannot edit body or jump heartCount by +5
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      heartCount: 1,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("hearts").doc(BOB_UID).set({
      userId: BOB_UID,
      createdAt: now,
    })
  );
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      heartCount: 6,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      body: "Editado por Bob",
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("posts").doc("post_1").delete());
  await assertSucceeds(aliceDb.collection("posts").doc("post_1").delete());
});

test("Chats and messages: participant-only access with denormalized memberUids", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext(CAROL_UID).firestore();
  const chatId = `${ALICE_UID}_${BOB_UID}`;
  const members = [ALICE_UID, BOB_UID];
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).set({
      memberUids: members,
      memberNames: { [ALICE_UID]: "Valeria", [BOB_UID]: "Mateo" },
      lastMessage: "Hola!",
      lastSenderId: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("chats")
      .doc(chatId)
      .collection("messages")
      .doc("msg_1")
      .set({
        senderId: ALICE_UID,
        memberUids: members,
        text: "Hola, me encantó tu estilo!",
        createdAt: now,
      })
  );

  // Aligned queries succeed for members
  await assertSucceeds(
    bobDb.collection("chats").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb
      .collection("chats")
      .doc(chatId)
      .collection("messages")
      .where("memberUids", "array-contains", BOB_UID)
      .get()
  );

  // Carol (non-member) is blocked everywhere
  await assertFails(carolDb.collection("chats").doc(chatId).get());
  await assertFails(
    carolDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").get()
  );
  await assertFails(
    carolDb
      .collection("chats")
      .doc(chatId)
      .collection("messages")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );
  await assertFails(
    carolDb.collection("chats").doc(chatId).collection("messages").get()
  );
  await assertFails(
    carolDb
      .collection("chats")
      .doc(chatId)
      .collection("messages")
      .doc("msg_2")
      .set({
        senderId: CAROL_UID,
        memberUids: members,
        text: "Intrusión",
        createdAt: now,
      })
  );

  // Messages are immutable
  await assertFails(
    aliceDb
      .collection("chats")
      .doc(chatId)
      .collection("messages")
      .doc("msg_1")
      .update({ text: "Alterado" })
  );
});

test("Safety reports: reporter creates and reads own reports only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      reporterId: ALICE_UID,
      targetId: CAROL_UID,
      targetType: "PROFILE",
      reason: "Acoso",
      details: "Mensaje ofensivo en el muro.",
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("reports").where("reporterId", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("reports").doc("rep_1").get());
  await assertFails(
    aliceDb.collection("reports").doc("rep_1").update({ reason: "Editado" })
  );
});
