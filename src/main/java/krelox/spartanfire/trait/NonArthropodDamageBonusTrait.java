package krelox.spartanfire.trait;

import com.iafenvoy.iceandfire.entity.DeathWormEntity;
import org.xiyu.spartanweaponryunofficial.api.WeaponMaterial;
import krelox.spartanfire.SpartanFire;
import krelox.spartantoolkit.BetterWeaponTrait;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class NonArthropodDamageBonusTrait extends BetterWeaponTrait {
    public NonArthropodDamageBonusTrait() {
        super("non-arthropod_damage_bonus", SpartanFire.MODID, TraitQuality.POSITIVE);
        setUniversal();
    }

    @Override
    public String getDescription() {
        return "+4.0 damage against non-arthropods and Death Worms";
    }

    @Override
    public void onHitEntity(WeaponMaterial material, ItemStack stack, LivingEntity target, LivingEntity attacker, Entity projectile) {
        boolean flag = true;
        if (attacker instanceof Player) {
            if (attacker.attackAnim > 0.2) {
                flag = false;
            }
        }

        if (flag) {
            if (!target.getType().is(EntityTypeTags.ARTHROPOD)) {
                target.hurt(attacker.level().damageSources().generic(), 5F);
            }

            if (target instanceof DeathWormEntity) {
                target.hurt(attacker.level().damageSources().generic(), 5F);
            }
        }
    }
}
