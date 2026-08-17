package krelox.spartanfire.trait;

import com.iafenvoy.iceandfire.registry.IafMobEffects;
import org.xiyu.spartanweaponryunofficial.api.WeaponMaterial;
import krelox.spartanfire.SpartanFire;
import krelox.spartantoolkit.BetterWeaponTrait;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public class IcedTrait extends BetterWeaponTrait {
    public IcedTrait() {
        super("iced", SpartanFire.MODID, TraitQuality.POSITIVE);
        setUniversal();
    }

    @Override
    public String getDescription() {
        return String.format(Locale.US, "Freezes foes for %d seconds", (100 + getLevel() * 100) / 20);
    }

    @Override
    public void onHitEntity(WeaponMaterial material, ItemStack stack, LivingEntity target, LivingEntity attacker, Entity projectile) {
        // Community Edition replaced Ice and Fire's frozen capability with a status effect.
        target.addEffect(new MobEffectInstance(IafMobEffects.FROZEN, 100 + getLevel() * 100));

        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100 + getLevel() * 100, 2));
    }
}
