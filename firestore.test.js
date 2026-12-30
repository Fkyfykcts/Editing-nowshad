const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validEditPayload(userId, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId,
    templateId: "space_cinematic",
    templateName: "Space Cinematic",
    category: "Sci-Fi",
    customPrompt: "Deep nebula rim lighting",
    overlayText: "NOWSHAD",
    fontFamily: "Orbitron",
    textColorHex: "#22D3EE",
    backgroundEffect: "Nebula Glow",
    intensity: 0.85,
    brightness: 0.05,
    contrast: 1.15,
    saturation: 1.1,
    blur: 0.0,
    aiSummary: "Soft frontal light, clean portrait framing.",
    localImagePath: "/data/user/0/com.aistudio.nowshad.qx7mkr/files/edits/edit_1.png",
    originalImagePath: "/data/user/0/com.aistudio.nowshad.qx7mkr/files/edits/orig_1.jpg",
    liked: false,
    createdAt: past,
    updatedAt: past,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection(`users/${ALICE_UID}/favorites`).get());
  await assertFails(unauth.collection(`users/${ALICE_UID}/recentEdits`).get());
  await assertFails(unauth.collection(`users/${ALICE_UID}/customTemplates`).get());
  await assertFails(
    unauth.doc(`users/${ALICE_UID}/favorites/space_cinematic`).set({
      userId: ALICE_UID,
      templateId: "space_cinematic",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can list empty user-scoped subcollections", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(alice.collection(`users/${ALICE_UID}/favorites`).get());
  await assertSucceeds(alice.collection(`users/${ALICE_UID}/recentEdits`).get());
  await assertSucceeds(alice.collection(`users/${ALICE_UID}/customTemplates`).get());
});

test("Favorites create, delete, and ghost-field / cross-user denial", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/favorites/cyberpunk`).set({
      userId: ALICE_UID,
      templateId: "cyberpunk",
      createdAt: now,
    })
  );

  // Cross-user read & write denied
  await assertFails(bob.doc(`users/${ALICE_UID}/favorites/cyberpunk`).get());
  await assertFails(bob.collection(`users/${ALICE_UID}/favorites`).get());
  await assertFails(bob.doc(`users/${ALICE_UID}/favorites/cyberpunk`).delete());

  // Mismatched templateId denied
  await assertFails(
    alice.doc(`users/${ALICE_UID}/favorites/neon_blue`).set({
      userId: ALICE_UID,
      templateId: "neon_green",
      createdAt: now,
    })
  );

  // Future timestamp denied
  await assertFails(
    alice.doc(`users/${ALICE_UID}/favorites/matrix_style`).set({
      userId: ALICE_UID,
      templateId: "matrix_style",
      createdAt: new Date(Date.now() + 60000),
    })
  );

  // Extra ghost field denied
  await assertFails(
    alice.doc(`users/${ALICE_UID}/favorites/ice_effect`).set({
      userId: ALICE_UID,
      templateId: "ice_effect",
      createdAt: now,
      isAdmin: true,
    })
  );

  await assertSucceeds(alice.doc(`users/${ALICE_UID}/favorites/cyberpunk`).delete());
});

test("RecentEdits create, partial update, validation bounds, and immutability", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/recentEdits/edit_101`).set(validEditPayload(ALICE_UID))
  );

  // Cross-user denied
  await assertFails(bob.doc(`users/${ALICE_UID}/recentEdits/edit_101`).get());
  await assertFails(
    bob.doc(`users/${ALICE_UID}/recentEdits/edit_101`).update({
      liked: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid partial update preserving createdAt and userId
  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/recentEdits/edit_101`).update({
      liked: true,
      overlayText: "LEGEND",
      intensity: 0.92,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation denied
  await assertFails(
    alice.doc(`users/${ALICE_UID}/recentEdits/edit_101`).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Out-of-range intensity denied
  await assertFails(
    alice.doc(`users/${ALICE_UID}/recentEdits/edit_101`).update({
      intensity: 2.5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Extra @DocumentId 'id' field denied on create
  await assertFails(
    alice.doc(`users/${ALICE_UID}/recentEdits/edit_102`).set(
      validEditPayload(ALICE_UID, { id: "edit_102" })
    )
  );

  // Invalid hex color denied
  await assertFails(
    alice.doc(`users/${ALICE_UID}/recentEdits/edit_103`).set(
      validEditPayload(ALICE_UID, { textColorHex: "not-a-color" })
    )
  );

  await assertSucceeds(alice.doc(`users/${ALICE_UID}/recentEdits/edit_101`).delete());
});

test("CustomTemplates create, update, and owner enforcement", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/customTemplates/preset_1`).set({
      userId: ALICE_UID,
      name: "Blade Runner Rain",
      prompt: "Rain-slicked cyan reflections with deep shadows",
      accentHex: "#22D3EE",
      createdAt: now,
    })
  );

  await assertSucceeds(
    alice.doc(`users/${ALICE_UID}/customTemplates/preset_1`).update({
      name: "Neo Tokyo Rain",
    })
  );

  await assertFails(
    bob.doc(`users/${ALICE_UID}/customTemplates/preset_1`).update({
      name: "Hijacked",
    })
  );

  await assertFails(
    alice.doc(`users/${ALICE_UID}/customTemplates/preset_2`).set({
      userId: BOB_UID,
      name: "Spoof",
      prompt: "Spoof owner",
      accentHex: "#A855F7",
      createdAt: now,
    })
  );
});
