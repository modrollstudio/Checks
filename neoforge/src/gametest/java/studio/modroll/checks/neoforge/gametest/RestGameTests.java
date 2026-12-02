package studio.modroll.checks.neoforge.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import studio.modroll.checks.Checks;
import studio.modroll.checks.gametest.RestScenarios;

@GameTestHolder(Checks.MOD_ID)
@PrefixGameTestTemplate(false)
public class RestGameTests {

    private static final String TEMPLATE = "empty";

    // A batch of its own: its rest lasts a few ticks, and other rest tests tick every rest on the server.
    @GameTest(template = TEMPLATE, batch = "rest_short")
    public void aShortRestSpendsHitDiceUntilFullHealth(GameTestHelper helper) {
        RestScenarios.aShortRestSpendsHitDiceUntilFullHealth(helper);
    }

    @GameTest(template = TEMPLATE, batch = "rest_no_dice")
    public void aShortRestWithoutHitDiceHealsNothing(GameTestHelper helper) {
        RestScenarios.aShortRestWithoutHitDiceHealsNothing(helper);
    }

    @GameTest(template = TEMPLATE, batch = "rest_min_heal")
    public void aHitDieHealsAtLeastOne(GameTestHelper helper) {
        RestScenarios.aHitDieHealsAtLeastOne(helper);
    }

    @GameTest(template = TEMPLATE, batch = "rest_given")
    public void anotherModGivesAShortRest(GameTestHelper helper) {
        RestScenarios.anotherModGivesAShortRest(helper);
    }

    @GameTest(template = TEMPLATE, batch = "rest_hit_dice_off")
    public void aShortRestWithHitDiceOffHealsNothing(GameTestHelper helper) {
        RestScenarios.aShortRestWithHitDiceOffHealsNothing(helper);
    }

    @GameTest(template = TEMPLATE, batch = "rest_breaks")
    public void aShortRestBreaks(GameTestHelper helper) {
        RestScenarios.aShortRestBreaks(helper);
    }

    @GameTest(template = TEMPLATE)
    public void aLongRestHealsAndRegainsHitDiceAndTraits(GameTestHelper helper) {
        RestScenarios.aLongRestHealsAndRegainsHitDiceAndTraits(helper);
    }

    @GameTest(template = TEMPLATE)
    public void restsSwitchOff(GameTestHelper helper) {
        RestScenarios.restsSwitchOff(helper);
    }

    @GameTest(template = TEMPLATE)
    public void aRestListenerThatThrowsIsSkipped(GameTestHelper helper) {
        RestScenarios.aRestListenerThatThrowsIsSkipped(helper);
    }
}
