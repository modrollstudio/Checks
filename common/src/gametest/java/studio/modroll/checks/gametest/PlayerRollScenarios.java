package studio.modroll.checks.gametest;

import static studio.modroll.checks.gametest.ScenarioSupport.expect;
import static studio.modroll.checks.gametest.ScenarioSupport.loginWatched;
import static studio.modroll.checks.gametest.ScenarioSupport.logout;
import static studio.modroll.checks.gametest.ScenarioSupport.newProfile;
import static studio.modroll.checks.gametest.ScenarioSupport.spawnCalm;
import static studio.modroll.checks.gametest.ScenarioSupport.withConfig;
import static studio.modroll.checks.gametest.ScenarioSupport.withD20s;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import studio.modroll.checks.data.ScoresConfig;
import studio.modroll.checks.score.ScoresRuntime;

public final class PlayerRollScenarios {

    private static final int PLAYER_PERMISSION = 0;
    private static final double NEAR = 4.0;
    private static final double FAR = 40.0;

    private PlayerRollScenarios() {}

    public static void aPlayerRollsForThemselvesAndPlayersNearbySeeIt(GameTestHelper helper) {
        List<Packet<?>> rollerSent = new ArrayList<>();
        List<Packet<?>> nearSent = new ArrayList<>();
        List<Packet<?>> farSent = new ArrayList<>();
        ServerPlayer roller = placed(helper, loginWatched(helper, newProfile("PrRoller"), rollerSent), 0);
        ServerPlayer near = placed(helper, loginWatched(helper, newProfile("PrNear"), nearSent), NEAR);
        ServerPlayer far = placed(helper, loginWatched(helper, newProfile("PrFar"), farSent), FAR);
        try {
            rollerSent.clear();
            nearSent.clear();
            farSent.clear();
            withD20s(() -> runAs(helper, roller, "checks roll dex 5"), 13);

            expectRollLine(helper, rollerSent, "the roller");
            expectRollLine(helper, nearSent, "a player " + NEAR + " blocks away");
            expect(helper, rollLines(farSent).isEmpty(), "a player " + FAR + " blocks away must not see the roll");
        } finally {
            logout(helper, roller);
            logout(helper, near);
            logout(helper, far);
        }
        helper.succeed();
    }

    public static void theShortFormRollsForThePlayerWhoRunsIt(GameTestHelper helper) {
        ServerPlayer roller = placed(helper, loginWatched(helper, newProfile("PrShort"), new ArrayList<>()), 0);
        try {
            int open = withD20s(() -> runAs(helper, roller, "checks roll stealth"), 9);
            int named = withD20s(() -> runAs(helper, roller, "checks roll PrShort stealth"), 9);
            int againstDc = withD20s(() -> runAs(helper, roller, "checks roll stealth 15"), 9);
            expect(
                    helper,
                    open == named && againstDc == open,
                    "the short form, the named form and the short form with a DC must all roll the runner's own"
                            + " stealth: " + open + ", " + named + ", " + againstDc);
        } finally {
            logout(helper, roller);
        }
        helper.succeed();
    }

    public static void aPlayerCannotRollForAnotherPlayer(GameTestHelper helper) {
        ServerPlayer roller = placed(helper, loginWatched(helper, newProfile("PrOther"), new ArrayList<>()), 0);
        ServerPlayer other = placed(helper, loginWatched(helper, newProfile("PrTarget"), new ArrayList<>()), NEAR);
        try {
            expectRefused(helper, roller, "checks roll PrTarget dex", "rolling for another player without op");
        } finally {
            logout(helper, roller);
            logout(helper, other);
        }
        helper.succeed();
    }

    public static void playerRollsOffMakeTheCommandOpOnly(GameTestHelper helper) {
        ServerPlayer roller = placed(helper, loginWatched(helper, newProfile("PrOff"), new ArrayList<>()), 0);
        try {
            withPlayerRolls(new ScoresConfig.PlayerRollSettings(false, 16.0), () -> {
                expectRefused(helper, roller, "checks roll dex", "a player's own roll with player rolls off");
                expectRefused(helper, roller, "checks roll PrOff dex", "a player's named roll with player rolls off");
                return null;
            });
        } finally {
            logout(helper, roller);
        }
        helper.succeed();
    }

    public static void aPlayerViewsOnlyThemselvesWithViewOthersOff(GameTestHelper helper) {
        ServerPlayer viewer = placed(helper, loginWatched(helper, newProfile("PgViewer"), new ArrayList<>()), 0);
        ServerPlayer other = placed(helper, loginWatched(helper, newProfile("PgOther"), new ArrayList<>()), NEAR);
        String mob = spawnCalm(helper, EntityType.ZOMBIE).getStringUUID();
        try {
            withViewOthers(false, () -> {
                runAs(helper, viewer, "checks get PgViewer");
                runAs(helper, viewer, "checks get PgViewer dex");
                expectRefused(helper, viewer, "checks get PgOther", "viewing another player with view_others off");
                expectRefused(helper, viewer, "checks get " + mob + " dex", "viewing a mob with view_others off");
                return null;
            });
        } finally {
            logout(helper, viewer);
            logout(helper, other);
        }
        helper.succeed();
    }

    public static void theShortFormGetShowsThePlayerWhoRunsIt(GameTestHelper helper) {
        List<Packet<?>> sent = new ArrayList<>();
        ServerPlayer viewer = placed(helper, loginWatched(helper, newProfile("PgShort"), sent), 0);
        try {
            sent.clear();
            runAs(helper, viewer, "checks get");
            List<String> lines = chatLines(sent);
            expect(
                    helper,
                    lines.stream().anyMatch(line -> line.startsWith("PgShort: str ")),
                    "/checks get with no target must show the runner's own scores, showed " + lines);
        } finally {
            logout(helper, viewer);
        }
        helper.succeed();
    }

    public static void viewOthersLetsAPlayerViewAnotherPlayerAndAMob(GameTestHelper helper) {
        ServerPlayer viewer = placed(helper, loginWatched(helper, newProfile("PgOnViewer"), new ArrayList<>()), 0);
        ServerPlayer other = placed(helper, loginWatched(helper, newProfile("PgOnOther"), new ArrayList<>()), NEAR);
        String mob = spawnCalm(helper, EntityType.ZOMBIE).getStringUUID();
        try {
            withViewOthers(true, () -> {
                runAs(helper, viewer, "checks get PgOnOther");
                runAs(helper, viewer, "checks get PgOnOther stealth");
                runAs(helper, viewer, "checks get " + mob);
                runAs(helper, viewer, "checks get " + mob + " dex");
                return null;
            });
        } finally {
            logout(helper, viewer);
            logout(helper, other);
        }
        helper.succeed();
    }

    private static ServerPlayer placed(GameTestHelper helper, ServerPlayer player, double east) {
        Vec3 pos = helper.absoluteVec(new Vec3(1.5 + east, 1, 1.5));
        player.moveTo(pos.x, pos.y, pos.z, 0, 0);
        return player;
    }

    private static int runAs(GameTestHelper helper, ServerPlayer player, String command) {
        try {
            return execute(helper, player, command);
        } catch (CommandSyntaxException e) {
            helper.fail("command \"" + command + "\" failed: " + e.getMessage());
            return 0;
        }
    }

    private static void expectRefused(GameTestHelper helper, ServerPlayer player, String command, String what) {
        try {
            execute(helper, player, command);
        } catch (CommandSyntaxException e) {
            return;
        }
        helper.fail(what + " must be refused");
    }

    private static int execute(GameTestHelper helper, ServerPlayer player, String command)
            throws CommandSyntaxException {
        return helper.getLevel()
                .getServer()
                .getCommands()
                .getDispatcher()
                .execute(command, player.createCommandSourceStack().withPermission(PLAYER_PERMISSION));
    }

    private static void expectRollLine(GameTestHelper helper, List<Packet<?>> sent, String who) {
        List<String> lines = rollLines(sent);
        expect(
                helper,
                lines.size() == 1 && lines.getFirst().startsWith("PrRoller rolls dex vs DC 5"),
                who + " must see one roll line naming the roller, saw " + lines);
    }

    private static List<String> rollLines(List<Packet<?>> sent) {
        return chatLines(sent).stream()
                .filter(line -> line.startsWith("PrRoller rolls"))
                .toList();
    }

    private static List<String> chatLines(List<Packet<?>> sent) {
        return sent.stream()
                .filter(packet -> packet instanceof ClientboundSystemChatPacket chat && !chat.overlay())
                .map(packet -> ((ClientboundSystemChatPacket) packet).content().getString())
                .toList();
    }

    private static <T> T withPlayerRolls(ScoresConfig.PlayerRollSettings patched, Supplier<T> body) {
        ScoresConfig live = ScoresRuntime.config();
        return withConfig(
                new ScoresConfig(
                        live.playerDefaults(),
                        live.derivation(),
                        live.profilesEnabled(),
                        live.skillsEnabled(),
                        live.proficiency(),
                        live.critfall(),
                        live.statScreenEnabled(),
                        live.creation(),
                        live.levelling(),
                        live.extensions(),
                        live.body(),
                        live.saves(),
                        live.traits(),
                        live.social(),
                        live.rollMessages(),
                        live.deathMessages(),
                        live.exploration(),
                        live.rest(),
                        patched,
                        live.viewOthers()),
                body);
    }

    private static <T> T withViewOthers(boolean patched, Supplier<T> body) {
        ScoresConfig live = ScoresRuntime.config();
        return withConfig(
                new ScoresConfig(
                        live.playerDefaults(),
                        live.derivation(),
                        live.profilesEnabled(),
                        live.skillsEnabled(),
                        live.proficiency(),
                        live.critfall(),
                        live.statScreenEnabled(),
                        live.creation(),
                        live.levelling(),
                        live.extensions(),
                        live.body(),
                        live.saves(),
                        live.traits(),
                        live.social(),
                        live.rollMessages(),
                        live.deathMessages(),
                        live.exploration(),
                        live.rest(),
                        live.playerRolls(),
                        patched),
                body);
    }
}
