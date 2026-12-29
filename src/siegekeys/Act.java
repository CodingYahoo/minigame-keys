package siegekeys;

enum Act {
    PRIMARY("Primary weapon"), SIDEARM("Sidearm"), GADGET("Gadget"), ABILITY("Operator ability"), DEVICE("Drone or cameras"), KNIFE("Knife"), HANDS("Hammer, hands, defuser"), MENU("Scoreboard"), LAST("Switch weapons"),
    RELOAD("Reload"), QUICK("Quick ability, pick up"), PING("Ping"), PRONE("Lie down"), THROW("Throw a new drone"),
    FIRE("Shoot"), AIM("Aim"), FORWARD("Walk forward"), BACK("Walk back"), LEFT("Walk left"), RIGHT("Walk right"), JUMP("Climb, rope"), SNEAK("Crouch"), SPRINT("Sprint"), LIST("Player list");

    final String title;

    Act(String title) { this.title = title; }
}
