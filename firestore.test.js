const { readFileSync } = require("node:fs");
const { describe, it, before, after, beforeEach } = require("node:test");
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");

const PROJECT_ID = "gen-lang-client-0626028086";
const DATABASE_ID = "ai-studio-android-kaos-8d9bb5c6-36f9-4e5a-8fdc-46c32f2a7f97";

let testEnv;

before(async () => {
  const rules = readFileSync("firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: "127.0.0.1",
      port: 8085,
    },
  });
});

after(async () => {
  await testEnv?.cleanup();
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

function dbFor(uid) {
  const ctx = uid ? testEnv.authenticatedContext(uid) : testEnv.unauthenticatedContext();
  return ctx.firestore(DATABASE_ID);
}

const nowPast = () => new Date(Date.now() - 2000);
const farFuture = () => new Date(Date.now() + 3600_000);

function makeProfile(uid, overrides = {}) {
  const ts = nowPast();
  return {
    userId: uid,
    name: "البطل",
    wins: 0,
    matchesPlayed: 0,
    unlockedGoldenSkin: false,
    equipGoldenSkin: false,
    selectedHero: "scientist",
    selectedSubject: "SCIENCE",
    selectedSemester: "FIRST",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function makeLeaderboard(uid, overrides = {}) {
  return {
    userId: uid,
    displayName: "البطل",
    heroClass: "scientist",
    wins: 3,
    matchesPlayed: 5,
    hasGoldenSkin: false,
    updatedAt: nowPast(),
    ...overrides,
  };
}

function makeLobby(hostId, overrides = {}) {
  const ts = nowPast();
  return {
    hostId,
    hostName: "المضيف",
    code: "AB12CD",
    subject: "SCIENCE",
    semester: "FIRST",
    status: "waiting",
    maxPlayers: 10,
    memberUids: [hostId],
    memberNames: ["المضيف"],
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

describe("KAOS Firestore Rules", () => {
  it("denies unauthenticated access to all collections", async () => {
    const db = dbFor(null);
    await assertFails(db.doc("users/u1").get());
    await assertFails(db.doc("users/u1").set(makeProfile("u1")));
    await assertFails(db.collection("leaderboard").get());
    await assertFails(db.collection("lobbies").where("status", "==", "waiting").get());
  });

  it("allows owner CRUD on /users/{uid} and denies cross-user access", async () => {
    const alice = dbFor("alice");
    const bob = dbFor("bob");
    const ref = alice.doc("users/alice");

    await assertSucceeds(ref.set(makeProfile("alice")));
    await assertSucceeds(ref.get());
    await assertSucceeds(
      ref.update({
        wins: 2,
        matchesPlayed: 3,
        unlockedGoldenSkin: true,
        equipGoldenSkin: true,
        updatedAt: nowPast(),
      })
    );
    await assertFails(bob.doc("users/alice").get());
    await assertFails(bob.doc("users/alice").set(makeProfile("alice")));
    await assertFails(bob.doc("users/alice").update({ wins: 99, updatedAt: nowPast() }));
    await assertSucceeds(ref.delete());
  });

  it("rejects ghost fields, oversized names, bad IDs, and future timestamps on /users", async () => {
    const alice = dbFor("alice");
    await assertFails(alice.doc("users/alice").set(makeProfile("alice", { role: "admin" })));
    await assertFails(alice.doc("users/alice").set(makeProfile("alice", { name: "x".repeat(40) })));
    await assertFails(alice.doc("users/alice").set(makeProfile("alice", { updatedAt: farFuture() })));
    await assertFails(alice.doc("users/alice").set(makeProfile("bob")));
    await assertFails(alice.doc("users/alice").set(makeProfile("alice", { wins: -1 })));
  });

  it("supports public signed-in leaderboard read and owner-only writes", async () => {
    const alice = dbFor("alice");
    const bob = dbFor("bob");
    await assertSucceeds(alice.doc("leaderboard/alice").set(makeLeaderboard("alice", { wins: 5 })));
    await assertSucceeds(bob.doc("leaderboard/bob").set(makeLeaderboard("bob", { wins: 12 })));

    await assertSucceeds(alice.collection("leaderboard").orderBy("wins", "desc").limit(20).get());
    await assertFails(bob.doc("leaderboard/alice").update({ wins: 999, updatedAt: nowPast() }));
    await assertFails(alice.doc("leaderboard/alice").set(makeLeaderboard("alice", { email: "leak@x.com" })));
  });

  it("allows lobby creation, waiting list query, member join/leave, and host start", async () => {
    const alice = dbFor("alice");
    const bob = dbFor("bob");
    const lobbyRefA = alice.doc("lobbies/lobby_1");
    const lobbyRefB = bob.doc("lobbies/lobby_1");

    await assertSucceeds(lobbyRefA.set(makeLobby("alice")));
    await assertSucceeds(bob.collection("lobbies").where("status", "==", "waiting").get());

    // Unfiltered list on lobbies must fail
    await assertFails(bob.collection("lobbies").get());

    // Non-host join
    await assertSucceeds(
      lobbyRefB.update({
        memberUids: ["alice", "bob"],
        memberNames: ["المضيف", "بوب"],
        updatedAt: nowPast(),
      })
    );

    // Non-host cannot start or change subject
    await assertFails(lobbyRefB.update({ status: "started", updatedAt: nowPast() }));
    await assertFails(lobbyRefB.update({ subject: "MATH", updatedAt: nowPast() }));

    // Host starts lobby
    await assertSucceeds(lobbyRefA.update({ status: "started", updatedAt: nowPast() }));

    // Member can still read started lobby; outsider cannot
    const charlie = dbFor("charlie");
    await assertSucceeds(lobbyRefB.get());
    await assertFails(charlie.doc("lobbies/lobby_1").get());

    // Non-host cannot delete; host can delete
    await assertFails(lobbyRefB.delete());
    await assertSucceeds(lobbyRefA.delete());
  });

  it("rejects invalid lobby IDs, bad statuses, and mismatched member lists", async () => {
    const alice = dbFor("alice");
    await assertFails(alice.doc("lobbies/bad id!").set(makeLobby("alice")));
    await assertFails(alice.doc("lobbies/lobby_bad").set(makeLobby("alice", { status: "started" })));
    await assertFails(
      alice.doc("lobbies/lobby_bad2").set(
        makeLobby("alice", {
          memberUids: ["alice"],
          memberNames: ["أ", "ب"],
        })
      )
    );
  });
});
