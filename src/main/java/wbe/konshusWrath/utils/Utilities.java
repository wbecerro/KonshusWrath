package wbe.konshusWrath.utils;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import wbe.acuaticLostWealth.AcuaticLostWealth;
import wbe.demetersTeachings.DemetersTeachings;
import wbe.gaiasFindings.GaiasFindings;
import wbe.konshusWrath.KonshusWrath;
import wbe.konshusWrath.config.BloodMoon;
import wbe.tartarusRiches.TartarusRiches;
import wbe.yggdrasilsBark.YggdrasilsBark;

import java.time.Instant;
import java.util.Map;
import java.util.Random;

public class Utilities {

    public void startBloodMoon(int duration, BloodMoon bloodMoon) {
        if(KonshusWrath.bloodMoonActive != null) {
            return;
        }

        World world = Bukkit.getServer().getWorld("world");
        if(bloodMoon.isClearWeather()) {
            world.setClearWeatherDuration(duration * 20);
        }

        world.setTime(bloodMoon.getPosition());
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);

        KonshusWrath.bloodMoonActive = bloodMoon;
        for(Player player : Bukkit.getOnlinePlayers()) {
            player.playSound(player, KonshusWrath.config.bloodMoonStart, 1F, 1F);
            activateChanceBoosts(player, KonshusWrath.bloodMoonActive);
        }
        Bukkit.broadcastMessage(KonshusWrath.messages.bloodMoonStart);

        Scheduler.bossBar.setProgress(1);
        Scheduler.bossBar.setVisible(true);
        Scheduler.bossBar.setTitle(KonshusWrath.bloodMoonActive.getBossbar());
        KonshusWrath.bloodMoonEndRunnable = new BukkitRunnable() {
            @Override
            public void run() {
                if(KonshusWrath.bloodMoonActive != null) {
                    endBloodMoon();
                }
            }
        }.runTaskLater(KonshusWrath.getInstance(), duration * 20L);

        double end = Instant.now().getEpochSecond() + duration;
        KonshusWrath.bloodMoonEnd = end;
        new BukkitRunnable() {
            @Override
            public void run() {
                if(KonshusWrath.bloodMoonActive == null) {
                    this.cancel();
                } else {
                    double now = end - Instant.now().getEpochSecond();
                    now = now < 0 ? 0 : now;
                    Scheduler.bossBar.setProgress(now / duration);
                }
            }
        }.runTaskTimer(KonshusWrath.getInstance(), 20L, 20L);
    }

    public void endBloodMoon() {
        KonshusWrath.bloodMoonEnd = 0;
        World world = Bukkit.getServer().getWorld("world");
        KonshusWrath.bloodMoonChance = KonshusWrath.config.baseChance;
        Scheduler.bossBar.setVisible(false);
        if(KonshusWrath.bloodMoonEndRunnable != null) {
            KonshusWrath.bloodMoonEndRunnable.cancel();
            KonshusWrath.bloodMoonEndRunnable = null;
        }

        for(Player player : Bukkit.getOnlinePlayers()) {
            player.playSound(player, KonshusWrath.config.bloodMoonEnd, 1F, 1F);
            deactivateChanceBoosts(player, KonshusWrath.bloodMoonActive);
        }

        KonshusWrath.bloodMoonActive = null;
        Bukkit.broadcastMessage(KonshusWrath.messages.bloodMoonEnd);

        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
    }

    public BloodMoon getBloodMoon() {
        Random random = new Random();
        int randomNumber = random.nextInt(KonshusWrath.config.totalBloodMoonWeight);
        int weight = 0;
        Map.Entry<BloodMoon, Integer> last = null;

        for(Map.Entry<BloodMoon, Integer> bloodMoon : KonshusWrath.config.bloodMoons.entrySet()) {
            weight += bloodMoon.getValue();
            if(randomNumber < weight) {
                return bloodMoon.getKey();
            }
            last = bloodMoon;
        }

        return last.getKey();
    }

    public String getTime(double time) {
        int hours = (int) (time / 3600);
        int minutes = (int) ((time - 3600 * hours) / 60);
        int seconds = (int) (time - hours * 3600 - minutes * 60);
        String timeLine = "";
        if(hours > 0) {
            timeLine += hours + "h ";
        }
        if(minutes > 0) {
            timeLine += minutes + "m ";
        }
        if(seconds > 0) {
            timeLine += seconds + "s";
        }
        return timeLine;
    }

    public Location getNearbyLocation(Player player, BloodMoon bloodMoon) {
        Location playerLocation = player.getLocation();
        Random random = new Random();

        double x = playerLocation.getX();
        double z = playerLocation.getZ();
        x = random.nextDouble(x - bloodMoon.getMobArea(), x + bloodMoon.getMobArea());
        z = random.nextDouble(z - bloodMoon.getMobArea(), z + bloodMoon.getMobArea());
        Location finalLocation = new Location(player.getWorld(), x, player.getWorld().getHighestBlockAt((int) x, (int) z).getY(), z);
        return finalLocation;
    }

    public BloodMoon getBloodMoonByName(String name) {
        for(BloodMoon bloodMoon : KonshusWrath.config.bloodMoons.keySet()) {
            if(bloodMoon.getId().equalsIgnoreCase(name)) {
                return bloodMoon;
            }
        }

        return null;
    }

    public void addChance(double chance) {
        KonshusWrath.bloodMoonChance += chance;
        if(chance > 0) {
            Bukkit.broadcastMessage(KonshusWrath.messages.addedChance.replace("%chance%", String.valueOf(chance)));
        } else if(chance < 0) {
            Bukkit.broadcastMessage(KonshusWrath.messages.removedChance.replace("%chance%", String.valueOf(chance * -1)));
        }
    }

    public void activateChanceBoosts(Player player, BloodMoon bloodMoon) {
        wbe.acuaticLostWealth.util.Utilities utilitiesFishing = AcuaticLostWealth.utilities;
        wbe.yggdrasilsBark.utils.Utilities utilitiesWoodcutting = YggdrasilsBark.utilities;
        wbe.tartarusRiches.utils.Utilities utilitiesMining = TartarusRiches.utilities;
        wbe.demetersTeachings.utils.Utilities utilitiesFarming = DemetersTeachings.utilities;
        wbe.gaiasFindings.utils.Utilities utilitiesExcavation = GaiasFindings.utilities;

        utilitiesFishing.addChanceToPlayer(player, bloodMoon.getFishingItemChance(), 0, "");
        utilitiesFishing.addChanceToPlayer(player, bloodMoon.getFishingCreatureChance(), 1, "");
        utilitiesFishing.addChanceToPlayer(player, bloodMoon.getFishingDoubleChance(), 2, "");
        utilitiesFishing.addChanceToPlayer(player, bloodMoon.getFishingTrophyChance(), 4, "");

        utilitiesWoodcutting.addChanceToPlayer(player, bloodMoon.getWoodcuttingItemChance(), 0, "");
        utilitiesWoodcutting.addChanceToPlayer(player, bloodMoon.getWoodcuttingCreatureChance(), 1, "");
        utilitiesWoodcutting.addChanceToPlayer(player, bloodMoon.getWoodcuttingDoubleChance(), 2, "");

        utilitiesMining.addChanceToPlayer(player, bloodMoon.getMiningGemChance(), 0);
        utilitiesMining.addChanceToPlayer(player, bloodMoon.getMiningDoubleChance(), 1);

        utilitiesFarming.addChanceToPlayer(player, bloodMoon.getFarmingFoodChance(), 0);
        utilitiesFarming.addChanceToPlayer(player, bloodMoon.getFarmingDoubleChance(), 1);

        utilitiesExcavation.addChanceToPlayer(player, bloodMoon.getExcavationRuneChance(), 0);
        utilitiesExcavation.addChanceToPlayer(player, bloodMoon.getExcavationDoubleChance(), 1);
    }

    public void deactivateChanceBoosts(Player player, BloodMoon bloodMoon) {
        wbe.acuaticLostWealth.util.Utilities utilitiesFishing = AcuaticLostWealth.utilities;
        wbe.yggdrasilsBark.utils.Utilities utilitiesWoodcutting = YggdrasilsBark.utilities;
        wbe.tartarusRiches.utils.Utilities utilitiesMining = TartarusRiches.utilities;
        wbe.demetersTeachings.utils.Utilities utilitiesFarming = DemetersTeachings.utilities;
        wbe.gaiasFindings.utils.Utilities utilitiesExcavation = GaiasFindings.utilities;

        utilitiesFishing.removeChanceFromPlayer(player, bloodMoon.getFishingItemChance(), 0, "");
        utilitiesFishing.removeChanceFromPlayer(player, bloodMoon.getFishingCreatureChance(), 1, "");
        utilitiesFishing.removeChanceFromPlayer(player, bloodMoon.getFishingDoubleChance(), 2, "");
        utilitiesFishing.removeChanceFromPlayer(player, bloodMoon.getFishingTrophyChance(), 4, "");

        utilitiesWoodcutting.removeChanceFromPlayer(player, bloodMoon.getWoodcuttingItemChance(), 0, "");
        utilitiesWoodcutting.removeChanceFromPlayer(player, bloodMoon.getWoodcuttingCreatureChance(), 1, "");
        utilitiesWoodcutting.removeChanceFromPlayer(player, bloodMoon.getWoodcuttingDoubleChance(), 2, "");

        utilitiesMining.removeChanceFromPlayer(player, bloodMoon.getMiningGemChance(), 0);
        utilitiesMining.removeChanceFromPlayer(player, bloodMoon.getMiningDoubleChance(), 1);

        utilitiesFarming.removeChanceFromPlayer(player, bloodMoon.getFarmingFoodChance(), 0);
        utilitiesFarming.removeChanceFromPlayer(player, bloodMoon.getFarmingDoubleChance(), 1);

        utilitiesExcavation.removeChanceFromPlayer(player, bloodMoon.getExcavationRuneChance(), 0);
        utilitiesExcavation.removeChanceFromPlayer(player, bloodMoon.getExcavationDoubleChance(), 1);
    }
}
