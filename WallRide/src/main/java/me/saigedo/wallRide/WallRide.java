package me.saigedo.wallRide;

import com.projectkorra.projectkorra.GeneralMethods;
import com.projectkorra.projectkorra.ProjectKorra;
import com.projectkorra.projectkorra.ability.AddonAbility;
import com.projectkorra.projectkorra.ability.ComboAbility;
import com.projectkorra.projectkorra.ability.CoreAbility;
import com.projectkorra.projectkorra.ability.EarthAbility;
import com.projectkorra.projectkorra.ability.util.ComboManager;
import com.projectkorra.projectkorra.attribute.Attribute;
import com.projectkorra.projectkorra.configuration.ConfigManager;
import com.projectkorra.projectkorra.util.ClickType;
import com.projectkorra.projectkorra.util.ParticleEffect;
import io.papermc.paper.math.BlockPosition;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;

public class WallRide extends EarthAbility implements AddonAbility, ComboAbility {

    private int depth;
    @Attribute(Attribute.COOLDOWN)
    private long cooldown;
    @Attribute(Attribute.DURATION)
    private long duration;

    @Attribute(Attribute.SPEED)
    private double speed;

    @Attribute(Attribute.RADIUS)
    private double radius;
    @Attribute(Attribute.KNOCKBACK)
    private double knockback;

    private boolean aircheck;
    private boolean shiftcheck;


    public WallRide(Player player) {
        super(player);
        this.speed = ConfigManager.getConfig().getDouble("ExtraAbilities.Saigedo.WallRide.Speed", 1.6);
        this.cooldown = ConfigManager.getConfig().getLong("ExtraAbilities.Saigedo.WallRide.Cooldown", 5000);
        this.duration = ConfigManager.getConfig().getLong("ExtraAbilities.Saigedo.WallRide.Duration", 5000);
        this.depth = ConfigManager.getConfig().getInt("ExtraAbilities.Saigedo.WallRide.Depth", 3);
        this.radius = ConfigManager.getConfig().getDouble("ExtraAbilities.Saigedo.WallRide.Radius", 3);
        this.knockback = ConfigManager.getConfig().getDouble("ExtraAbilities.Saigedo.WallRide.Knockback", 1.3);
        this.shiftcheck = ConfigManager.getConfig().getBoolean("ExtraAbilities.Saigedo.WallRide.HoldShift", true);
        this.aircheck = ConfigManager.getConfig().getBoolean("ExtraAbilities.Saigedo.WallRide.PresistInAir", true);






        if (!this.bPlayer.canBendIgnoreBinds(this) || CoreAbility.getAbility(this.player, WallRide.class) != null) {
            return;
        }
        if(!wallcheck()){
            return;
        }

        start();
    }

    @Override
    public void progress() {
        //Bukkit.broadcastMessage("WallRide tick");
        if (System.currentTimeMillis() > getStartTime() + duration) {
            remove();
            return;
        }
        if(shiftcheck){
            if(!player.isSneaking()){
                remove();
                return;
            }
        }

        if (aircheck){
            if(!wallcheck() && player.isOnGround()){
                remove();
                return;
            }
        } else {
            if(!wallcheck()){
                remove();
                return;
            }
        }

        if(wallcheck()){
            //Particles
            ParticleEffect.CRIT.display(player.getLocation(), 4, Math.random(), Math.random(), Math.random(), 0);
            ParticleEffect.BLOCK_CRACK.display(player.getLocation(), 3, Math.random(), Math.random(), Math.random(), 0.1, Material.STONE.createBlockData());
            EarthAbility.playEarthbendingSound(player.getLocation());


            //Movement
            Vector dir = player.getLocation().getDirection();
            dir.multiply(speed);
            GeneralMethods.setVelocity(this, player, dir);

            Location plocation = player.getLocation();
            for (Entity entity : plocation.getWorld().getNearbyEntities(plocation, radius, radius, radius)) {
                if (!(entity instanceof LivingEntity living)) continue;
                //if (living == player) continue;
                if (living.getLocation().distance(plocation) > radius) continue;

                Vector KnockbackV =  entity.getLocation().getDirection().subtract(player.getLocation().getDirection()).normalize();
                KnockbackV.multiply(knockback);
                GeneralMethods.setVelocity(this, entity, KnockbackV);

            }

        }

    }

    @Override
    public void remove() {
        super.remove();
        bPlayer.addCooldown(this);
    }

    public boolean wallcheck() {
        Block playerPos = player.getLocation().getBlock();

        return depthCheck(playerPos.getRelative(0, 0, -1)) ||
            depthCheck(playerPos.getRelative(0, 0, 1)) ||
            depthCheck(playerPos.getRelative(1, 0, 0)) ||
            depthCheck(playerPos.getRelative(-1, 0, 0));
    }

    public boolean depthCheck(Block block) {
        if (!isEarthbendable(block)) {
            return false;
        }

        BlockFace direction;

        int dx = block.getX() - player.getLocation().getBlock().getX();
        int dz = block.getZ() - player.getLocation().getBlock().getZ();

        if (dx == 1) {
            direction = BlockFace.EAST;
        } else if (dx == -1) {
            direction = BlockFace.WEST;
        } else if (dz == 1) {
            direction = BlockFace.SOUTH;
        } else if (dz == -1) {
            direction = BlockFace.NORTH;
        } else {
            return false;
        }

        for (int i = 1; i < depth; i++) {
            Block check = block.getRelative(direction, i);

            if (!isEarthbendable(check)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean isSneakAbility() {
        return true;
    }

    @Override
    public boolean isHarmlessAbility() {
        return false;
    }

    @Override
    public long getCooldown() {
        return cooldown;
    }

    @Override
    public String getName() {
        return "WallRide";
    }

    @Override
    public Location getLocation() {
        return this.bPlayer.getPlayer().getLocation();
    }

    @Override
    public String getDescription() {
        int depth = ConfigManager.getConfig().getInt("ExtraAbilities.Saigedo.WallRide.Depth");

        return "Allows Earth benders to ride along deep walls(requires " + depth + " deep walls)";
    }

    @Override
    public String getInstructions() {
        return """
                            Catapult (Right Click 2x on a block) ->\s
                            EarthSurf (Hold Sneak)""";
    }

    @Override
    public void load() {

        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.Saigedo.WallRide.Speed", 1.6);
        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.Saigedo.WallRide.Cooldown", 5000);
        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.Saigedo.WallRide.Duration", 5000);
        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.Saigedo.WallRide.Depth", 3);
        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.Saigedo.WallRide.Radius", 3);
        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.Saigedo.WallRide.Knockback", 1.3);
        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.Saigedo.WallRide.HoldShift", true);
        ConfigManager.defaultConfig.get().addDefault("ExtraAbilities.Saigedo.WallRide.PresistInAir", true);


        ConfigManager.defaultConfig.save();
        Bukkit.getLogger().info("WallRide Loaded!");
    }

    @Override
    public void stop() {

    }

    @Override
    public String getAuthor() {
        return "Saigedo";
    }

    @Override
    public String getVersion() {
        return "1.0";
    }

    @Override
    public Object createNewComboInstance(Player player) {
        return new WallRide(player);
    }

    @Override
    public ArrayList<ComboManager.AbilityInformation> getCombination() {

        ArrayList<ComboManager.AbilityInformation> combo = new ArrayList<>();
        combo.add(new ComboManager.AbilityInformation("Catapult", ClickType.RIGHT_CLICK_BLOCK));
        combo.add(new ComboManager.AbilityInformation("Catapult", ClickType.RIGHT_CLICK_BLOCK));
        combo.add(new ComboManager.AbilityInformation("EarthSurf", ClickType.SHIFT_DOWN));
        return combo;
    }
}
