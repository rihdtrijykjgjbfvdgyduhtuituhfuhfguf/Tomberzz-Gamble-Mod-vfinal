package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The 50 giveaway minigames and the factory that builds them. */
public final class Games {
    public static final List<GameDef> ALL = new ArrayList<>();

    private static void add(String id, String name, String arch, String blurb, int c1, int c2, String item, String a, String b) {
        ALL.add(new GameDef(id, name, arch, blurb, c1, c2, item, a, b));
    }

    static {
        // ---- races (horizontal lanes)
        add("pig_derby", "Pig Derby", "RACE", "Saddle up! The first pig over the line wins.", 0xFF4C8C3A, 0xFF2E5E26, "carrot_on_a_stick", "Oink!", "");
        add("minecart_rush", "Minecart Rush", "RACE", "Rails, sparks and zero brakes.", 0xFF5B5B66, 0xFF34343E, "minecart", "Clack!", "");
        add("snail_marathon", "Snail Marathon", "RACE", "Painfully slow. Painfully fair.", 0xFF56783F, 0xFF35502A, "slime_ball", "Slooow", "");
        add("creeper_sprint", "Creeper Sprint", "RACE", "Sssprint! Do not stop or you go boom.", 0xFF2F8F3F, 0xFF1B5A27, "creeper_spawn_egg", "Ssss...", "");
        add("boat_regatta", "Boat Regatta", "RACE", "Paddle hard across the open sea.", 0xFF2D6FB5, 0xFF1B4A85, "oak_boat", "Splash!", "");
        add("elytra_rally", "Elytra Rally", "RACE", "Glide through the clouds, rockets optional.", 0xFF4F8FE0, 0xFF9CCBFF, "elytra", "Whoosh!", "");
        add("chicken_chase", "Chicken Chase", "RACE", "Bawk bawk! The fastest bird takes it.", 0xFFB58A3A, 0xFF86641F, "egg", "Bawk!", "");
        // ---- climbs (vertical races)
        add("parkour_tower", "Parkour Tower", "CLIMB", "Leap, climb, do not look down.", 0xFF3A3A5A, 0xFF1E1E36, "ladder", "Jump!", "");
        add("mount_notch", "Mount Notch", "CLIMB", "Race to the snowy peak.", 0xFF8FA6C4, 0xFF566A86, "iron_pickaxe", "Climb!", "");
        add("beanstalk_climb", "Beanstalk Climb", "CLIMB", "Up the giant beanstalk to the clouds.", 0xFF9AD6FF, 0xFF2F8F3F, "vine", "Up!", "");
        add("lava_ascent", "Lava Ascent", "CLIMB", "The lava is rising. Climb faster!", 0xFF4A1208, 0xFFD9531E, "blaze_powder", "Hot!", "");
        // ---- wheels
        add("wheel_of_loot", "Wheel of Loot", "WHEEL", "Spin the wheel, claim the loot.", 0xFF2A2A44, 0xFF14142A, "chest", "", "");
        add("totem_spin", "Totem Spin", "WHEEL", "The totem decides who cheats death.", 0xFF3D2A5A, 0xFF1C1230, "totem_of_undying", "", "");
        add("doom_roulette", "Roulette of Doom", "WHEEL", "Red or black? Everyone is on red.", 0xFF5A1A1A, 0xFF2A0A0A, "redstone", "", "");
        add("compass_spin", "Compass Spin", "WHEEL", "Follow the needle to the winner.", 0xFF1A4A5A, 0xFF0C2530, "compass", "", "");
        add("spawner_spin", "Spawner Spin", "WHEEL", "Something nasty spawns a winner.", 0xFF1F2A2A, 0xFF0C1414, "spawner", "", "");
        // ---- arenas (floor disappears)
        add("spleef_showdown", "Spleef Showdown", "ARENA", "Snow floor, shovels, and gravity.", 0xFFC9DDF0, 0xFF5E7C99, "diamond_shovel", "", "");
        add("floor_is_lava", "Floor Is Lava", "ARENA", "Do not touch the floor. Seriously.", 0xFF77777F, 0xFF8A2A0A, "lava_bucket", "", "");
        add("tnt_run", "TNT Run", "ARENA", "Keep running, the sand keeps dropping.", 0xFFE0D6A0, 0xFF5A1F1F, "tnt", "", "");
        add("void_drop", "Void Drop", "ARENA", "End stone islands over a bottomless void.", 0xFFE6E6B0, 0xFF0A0614, "ender_pearl", "", "");
        add("wither_storm", "Wither Storm", "ARENA", "The ground rots away under your feet.", 0xFF3E3E48, 0xFF0A0A0E, "wither_skeleton_skull", "", "");
        add("hunger_games", "Hunger Games", "ARENA", "May the odds be ever in your favor.", 0xFF5A8A44, 0xFF243A1A, "bow", "", "");
        // ---- storms (shrinking circle)
        add("shrinking_storm", "Shrinking Storm", "STORM", "The circle closes. Stay inside.", 0xFF2B3A55, 0xFF6A2BB0, "clock", "", "");
        add("blizzard_zone", "Blizzard Zone", "STORM", "A blizzard rolls in from every side.", 0xFF8FB4D8, 0xFFE8F4FF, "snowball", "", "");
        add("sandstorm_oasis", "Sandstorm Oasis", "STORM", "Reach the oasis before the sand does.", 0xFFD8B46A, 0xFF9A6A2A, "cactus", "", "");
        // ---- boss raids (last hit wins)
        add("ender_dragon", "Beat the Ender Dragon", "BOSS", "Everyone attacks. The last hit wins!", 0xFF2A1A44, 0xFF0A0614, "dragon_head", "Ender Dragon", "");
        add("wither_raid", "Wither Raid", "BOSS", "Three heads, one winner.", 0xFF30303A, 0xFF0E0E12, "nether_star", "The Wither", "");
        add("warden_hunt", "Warden Hunt", "BOSS", "Be quiet. Then hit it hard.", 0xFF0E3A3A, 0xFF041414, "sculk_catalyst", "The Warden", "");
        add("giant_slime", "Giant Slime Bash", "BOSS", "Bounce back and bash it to goo.", 0xFF3C8F2A, 0xFF16400E, "slime_block", "Giant Slime", "");
        add("elder_guardian", "Elder Guardian Siege", "BOSS", "Beware the stare of the deep.", 0xFF1F6F7A, 0xFF08262C, "prismarine_shard", "Elder Guardian", "");
        // ---- hot potato style
        add("hot_potato", "Hot Potato", "POTATO", "Pass it fast before it blows!", 0xFF8A5A2A, 0xFF3C260E, "baked_potato", "", "");
        add("tnt_tag", "TNT Tag", "POTATO", "You are it. Tag someone else!", 0xFF8A2A2A, 0xFF3A0E0E, "tnt", "", "");
        add("creeper_fuse", "Creeper Fuse Pass", "POTATO", "A lit creeper egg. Do not hold it.", 0xFF2F7F3F, 0xFF123A1C, "gunpowder", "", "");
        // ---- meter contests (highest score wins)
        add("tomberzz_burp", "Tomberzz's Burp", "METER", "The loudest burp in the server wins.", 0xFF6A4A2A, 0xFF2A1A0A, "cooked_porkchop", "dB", "entity.player.burp");
        add("villager_hmm", "Villager Hmm Contest", "METER", "Who does the best Hmm?", 0xFF7A5A3A, 0xFF2E2012, "emerald", "hmm", "entity.villager.ambient");
        add("milk_chug", "Milk Chug", "METER", "Chug chug chug! Biggest gulp wins.", 0xFFD8E4F0, 0xFF7A8EA6, "milk_bucket", "L", "entity.generic.drink");
        add("flex_fest", "Flex Fest", "METER", "Show off those blocky biceps.", 0xFF6A6A7A, 0xFF2A2A34, "iron_block", "kg", "entity.iron_golem.hurt");
        add("dance_off", "Dance-Off", "METER", "Groove to the note block beat.", 0xFF8A2A8A, 0xFF2A0A3A, "music_disc_cat", "pts", "block.note_block.bass");
        add("sneeze_meter", "Sneeze-o-Meter", "METER", "Ah... ah... ACHOO! Strongest sneeze wins.", 0xFF6AA6A0, 0xFF1E4A46, "feather", "mph", "entity.cat.hiss");
        // ---- chests (reveal)
        add("treasure_chests", "Treasure Chests", "CHESTS", "One chest hides the prize.", 0xFF6A4A2A, 0xFF2A1A0A, "diamond", "", "");
        add("shulker_surprise", "Shulker Surprise", "CHESTS", "Open the shulkers. Mind the bite.", 0xFF7A4A8A, 0xFF2A1233, "nether_star", "", "");
        add("pinata_smash", "Pinata Smash", "CHESTS", "Whack it open for the winner.", 0xFFD84A8A, 0xFF7A1F4A, "cake", "", "");
        add("mystery_eggs", "Mystery Eggs", "CHESTS", "Something hatches. Someone wins.", 0xFF3A6A8A, 0xFF12263A, "dragon_egg", "", "");
        add("gift_boxes", "Gift Boxes", "CHESTS", "Unwrap them all.", 0xFFB02A2A, 0xFF3A0E0E, "gold_ingot", "", "");
        // ---- plinko
        add("gravel_plinko", "Gravel Plinko", "PLINKO", "Drop through the pegs into the WIN slot.", 0xFF55555E, 0xFF22222A, "gravel", "", "");
        add("sand_cascade", "Sand Cascade", "PLINKO", "Grains tumble down to the jackpot.", 0xFFC8B06A, 0xFF6A5A2A, "sand", "", "");
        add("coin_drop", "Coin Drop", "PLINKO", "Gold coins bounce toward fortune.", 0xFF2A4A2A, 0xFF0E1E0E, "gold_nugget", "", "");
        // ---- duels (bracket)
        add("sword_duels", "Sword Duels", "DUEL", "A knockout bracket of sword fights.", 0xFF4A4A5A, 0xFF1E1E28, "iron_sword", "sword", "");
        add("rock_paper_shears", "Rock Paper Shears", "DUEL", "A tournament of the classic hand game.", 0xFF3A5A7A, 0xFF121E2E, "shears", "rps", "");
        add("gladiator_pit", "Gladiator Pit", "DUEL", "Axes out, last gladiator standing.", 0xFF7A3A1A, 0xFF2E1408, "netherite_axe", "axe", "");
    }

    private Games() {}

    public static GameDef byId(String id) {
        for (GameDef d : ALL) if (d.id().equals(id)) return d;
        return ALL.get(0);
    }

    public static String[] ids() { return ALL.stream().map(GameDef::id).toArray(String[]::new); }
    public static String[] names() { return ALL.stream().map(GameDef::name).toArray(String[]::new); }

    /** Builds the animation for one round. names are the players shown; winner is an index into names. */
    public static Minigame create(GameDef d, List<String> names, int winner, Random rng) {
        return switch (d.arch()) {
            case "CLIMB" -> new RaceGame(d, names, winner, rng, true);
            case "WHEEL" -> new WheelGame(d, names, winner, rng);
            case "ARENA" -> new ArenaGame(d, names, winner, rng);
            case "STORM" -> new StormGame(d, names, winner, rng);
            case "BOSS" -> new BossGame(d, names, winner, rng);
            case "POTATO" -> new PotatoGame(d, names, winner, rng);
            case "METER" -> new MeterGame(d, names, winner, rng);
            case "CHESTS" -> new ChestGame(d, names, winner, rng);
            case "PLINKO" -> new PlinkoGame(d, names, winner, rng);
            case "DUEL" -> new DuelGame(d, names, winner, rng);
            default -> new RaceGame(d, names, winner, rng, false);
        };
    }
}
