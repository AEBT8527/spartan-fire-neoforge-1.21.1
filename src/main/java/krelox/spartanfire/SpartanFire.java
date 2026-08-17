package krelox.spartanfire;

import com.iafenvoy.iceandfire.registry.IafTiers;
import com.iafenvoy.iceandfire.registry.IafItems;
import com.mojang.datafixers.util.Either;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.api.crafting.condition.TypeDisabledCondition;
import org.xiyu.spartanweaponryunofficial.api.data.model.ModelGenerator;
import org.xiyu.spartanweaponryunofficial.api.data.recipe.ConditionalShapelessRecipeBuilder;
import org.xiyu.spartanweaponryunofficial.api.trait.WeaponTrait;
import it.unimi.dsi.fastutil.Pair;
import krelox.spartanfire.trait.*;
import krelox.spartantoolkit.*;
import net.minecraft.ChatFormatting;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

@Mod(SpartanFire.MODID)
public class SpartanFire extends SpartanAddon {
    public static final String MODID = "spartanfire";

    public static final WeaponMap WEAPONS = new WeaponMap();
    public static final DeferredRegister<Item> ITEMS = itemRegister(MODID);
    public static final DeferredRegister<WeaponTrait> TRAITS = traitRegister(MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = tabRegister(MODID);

    // Traits
    public static final DeferredHolder<WeaponTrait, WeaponTrait> ICE_DRAGON_DAMAGE_BONUS_I = registerTrait(TRAITS, new IceDragonDamageBonusTrait().setLevel(1));
    public static final DeferredHolder<WeaponTrait, WeaponTrait> ICE_DRAGON_DAMAGE_BONUS_II = registerTrait(TRAITS, new IceDragonDamageBonusTrait().setLevel(2));
    public static final DeferredHolder<WeaponTrait, WeaponTrait> FIRE_DRAGON_DAMAGE_BONUS_I = registerTrait(TRAITS, new FireDragonDamageBonusTrait().setLevel(1));
    public static final DeferredHolder<WeaponTrait, WeaponTrait> FIRE_DRAGON_DAMAGE_BONUS_II = registerTrait(TRAITS, new FireDragonDamageBonusTrait().setLevel(2));
    public static final DeferredHolder<WeaponTrait, WeaponTrait> FLAMED_I = registerTrait(TRAITS, new FlamedTrait().setLevel(1).setMagnitude(5F));
    public static final DeferredHolder<WeaponTrait, WeaponTrait> FLAMED_II = registerTrait(TRAITS, new FlamedTrait().setLevel(2).setMagnitude(15F));
    public static final DeferredHolder<WeaponTrait, WeaponTrait> ICED_I = registerTrait(TRAITS, new IcedTrait().setLevel(1));
    public static final DeferredHolder<WeaponTrait, WeaponTrait> ICED_II = registerTrait(TRAITS, new IcedTrait().setLevel(2));
    public static final DeferredHolder<WeaponTrait, WeaponTrait> SHOCKED = registerTrait(TRAITS, new ShockedTrait());
    public static final DeferredHolder<WeaponTrait, WeaponTrait> NON_ARTHROPOD_DAMAGE_BONUS = registerTrait(TRAITS, new NonArthropodDamageBonusTrait());
    public static final DeferredHolder<WeaponTrait, WeaponTrait> POISONED = registerTrait(TRAITS, new PoisonedTrait());

    // Materials
    public static final ArrayList<SpartanMaterial> MATERIALS = new ArrayList<>();
    public static final SpartanMaterial DRAGON_BONE = material("dragon_bone",
            IafTiers.DRAGONBONE_TOOL_MATERIAL, "c:bones/dragon");
    public static final SpartanMaterial FLAMED_DRAGON_BONE = material("flamed_dragon_bone",
            IafTiers.BLOODED_DRAGONBONE_TOOL_MATERIAL, "c:bones/dragon", ICE_DRAGON_DAMAGE_BONUS_II, FLAMED_I);
    public static final SpartanMaterial ICED_DRAGON_BONE = material("iced_dragon_bone",
            IafTiers.BLOODED_DRAGONBONE_TOOL_MATERIAL, "c:bones/dragon", FIRE_DRAGON_DAMAGE_BONUS_II, ICED_I);
    public static final SpartanMaterial LIGHTNING_DRAGON_BONE = material("lightning_dragon_bone",
            IafTiers.BLOODED_DRAGONBONE_TOOL_MATERIAL, "c:bones/dragon", ICE_DRAGON_DAMAGE_BONUS_I, FIRE_DRAGON_DAMAGE_BONUS_I, SHOCKED);

    // Ice and Fire Community Edition removed all Myrmex content (no MYRMEX_CHITIN_TOOL_MATERIAL,
    // no MYRMEX_STINGER item, no chitin tags), so the four Myrmex materials this addon used to add
    // - desert/jungle chitin and their stinger upgrades - have nothing to be built from and are
    // dropped. NON_ARTHROPOD_DAMAGE_BONUS and POISONED stay registered so existing saves and any
    // datapack referencing them still resolve.

    public static final SpartanMaterial FIRE_DRAGONSTEEL = material("fire_dragonsteel",
            IafTiers.DRAGONSTEEL_FIRE, "c:ingots/fire_dragonsteel", FLAMED_II);
    public static final SpartanMaterial ICE_DRAGONSTEEL = material("ice_dragonsteel",
            IafTiers.DRAGONSTEEL_ICE, "c:ingots/ice_dragonsteel", ICED_II);
    public static final SpartanMaterial LIGHTNING_DRAGONSTEEL = material("lightning_dragonsteel",
            IafTiers.DRAGONSTEEL_LIGHTNING, "c:ingots/lightning_dragonsteel", SHOCKED);

    @SafeVarargs
    private static SpartanMaterial material(String name, Tier tier, String tagPath, DeferredHolder<WeaponTrait, WeaponTrait>... traits) {
        SpartanMaterial material = new SpartanMaterial(name, MODID, tier, ItemTags.create(ResourceLocation.parse(tagPath)), traits) {
            @Override
            public TagKey<Item> getStick() {
                return WITHERBONE;
            }

            @Override
            public ItemLike getHandle() {
                return WITHERBONE_HANDLE.get();
            }

            @Override
            public ItemLike getPole() {
                return WITHERBONE_POLE.get();
            }
        };
        MATERIALS.add(material);
        return material;
    }

    @SuppressWarnings("unused")
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SPARTAN_FIRE_TAB = registerTab(TABS, MODID, () -> WEAPONS.get(FLAMED_DRAGON_BONE, WeaponType.GREATSWORD).get(),
            (parameters, output) -> ITEMS.getEntries().forEach(item -> output.accept(item.get())));

    public static final DeferredHolder<Item, Item> WITHERBONE_HANDLE = ITEMS.register("witherbone_handle", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> WITHERBONE_POLE = ITEMS.register("witherbone_pole", () -> new Item(new Item.Properties()));

    private static final TagKey<Item> WITHERBONE = ItemTags.create(ResourceLocation.parse("c:bones/wither"));

    public SpartanFire(IEventBus bus) {
        NeoForge.EVENT_BUS.register(this);

        registerSpartanWeapons(bus, ITEMS);
        ITEMS.register(bus);
        TRAITS.register(bus);
        TABS.register(bus);
    }

    @SubscribeEvent
    public void gatherTooltipComponents(RenderTooltipEvent.GatherComponents event) {
        if (event.getItemStack().getItem() instanceof WeaponItem weapon && (weapon.getMaterial().equals(FLAMED_DRAGON_BONE) || weapon.getMaterial().equals(ICED_DRAGON_BONE) || weapon.getMaterial().equals(LIGHTNING_DRAGON_BONE))) {
            event.getTooltipElements().add(1, Either.left(Component.translatable("item.iceandfire.legendary_weapon.desc").withStyle(ChatFormatting.GOLD)));
        }
    }

    @Override
    protected void addTranslations(LanguageProvider provider, Function<DeferredHolder<?, ?>, String> formatName) {
        super.addTranslations(provider, formatName);
        provider.add(WITHERBONE_HANDLE.get(), "Witherbone Handle");
        provider.add(WITHERBONE_POLE.get(), "Witherbone Pole");
    }

    @Override
    protected void registerModels(ItemModelProvider provider, ModelGenerator generator) {
        super.registerModels(provider, generator);
        provider.basicItem(WITHERBONE_HANDLE.get());
        generator.createSimpleModel(WITHERBONE_POLE.get(), ResourceLocation.fromNamespaceAndPath(ModSpartanWeaponry.ID, "item/base/pole"));
    }

    @Override
    protected void buildCraftingRecipes(RecipeOutput consumer) {
        TriConsumer<ShapelessRecipeBuilder, Integer, TagKey<Item>> witherboneRecipe = (builder, witherboneCount, ingredient) -> builder
                .requires(Ingredient.of(WITHERBONE), witherboneCount)
                .requires(ingredient)
                .group(BuiltInRegistries.ITEM.getKey(builder.getResult()).toString())
                .unlockedBy("has_witherbone", has(WITHERBONE))
                .save(consumer, BuiltInRegistries.ITEM.getKey(builder.getResult()).withSuffix("_from_" + ingredient.location().getPath()));

        witherboneRecipe.accept(ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WITHERBONE_HANDLE.get()), 1, Tags.Items.STRINGS);
        witherboneRecipe.accept(ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WITHERBONE_HANDLE.get(), 4), 4, ItemTags.WOOL);
        witherboneRecipe.accept(ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WITHERBONE_HANDLE.get(), 4), 4, Tags.Items.LEATHERS);

        witherboneRecipe.accept(ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WITHERBONE_POLE.get(), 4), 8, ItemTags.WOOL);
        witherboneRecipe.accept(ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, WITHERBONE_POLE.get(), 4), 8, Tags.Items.LEATHERS);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, WITHERBONE_POLE.get())
                .define('|', WITHERBONE)
                .define('#', Tags.Items.STRINGS)
                .pattern("| ")
                .pattern("|#")
                .pattern("| ")
                .group(WITHERBONE_POLE.getId().toString())
                .unlockedBy("has_witherbone", has(WITHERBONE))
                .save(consumer, WITHERBONE_POLE.getId() + "_from_string");

        Map<SpartanMaterial, DeferredHolder<Item, Item>> dragonBlood = Map.of(
                FLAMED_DRAGON_BONE, IafItems.FIRE_DRAGON_BLOOD,
                ICED_DRAGON_BONE, IafItems.ICE_DRAGON_BLOOD,
                LIGHTNING_DRAGON_BONE, IafItems.LIGHTNING_DRAGON_BLOOD
        );

        WEAPONS.forEach((key, item) -> {
            SpartanMaterial material = key.first();
            WeaponType type = key.second();
            if (material.equals(FLAMED_DRAGON_BONE) || material.equals(ICED_DRAGON_BONE) || material.equals(LIGHTNING_DRAGON_BONE)) {
                DeferredHolder<Item, Item> blood = dragonBlood.get(material);
                ConditionalShapelessRecipeBuilder.shapeless(item.get())
                        .requires(WEAPONS.get(DRAGON_BONE, type).get())
                        .requires(blood.get())
                        .group(ModSpartanWeaponry.ID + ":" + type.name().toLowerCase())
                        .condition(new TypeDisabledCondition(List.of(type.name().toLowerCase())))
                        .unlockedBy("has_" + blood.getId().getPath(), has(blood.get()))
                        .save(consumer);
            } else {
                type.recipe.accept(getWeaponMap(), consumer, material);
            }
        });
    }

    @Override
    public String modid() {
        return MODID;
    }

    @Override
    public List<SpartanMaterial> getMaterials() {
        return MATERIALS;
    }

    @Override
    public WeaponMap getWeaponMap() {
        return WEAPONS;
    }
}
