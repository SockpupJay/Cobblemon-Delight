package net.sockpupjay.cobblemondelight.event;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.sockpupjay.cobblemondelight.CobblemonDelight;
import net.sockpupjay.cobblemondelight.item.ModItems;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = CobblemonDelight.MOD_ID)
public class ModEvents {

    private static final ResourceLocation POKEMON_ID = ResourceLocation.fromNamespaceAndPath("cobblemon", "pokemon");
    private static Map<Item, Item> replacements;

    private static Map<Item, Item> getReplacements() {
        if (replacements == null) {
            replacements = Map.of(
                    Items.BEEF, ModItems.RAW_POKEBEEF.get(),
                    Items.CHICKEN, ModItems.RAW_POKECHICKEN.get(),
                    Items.COD, ModItems.RAW_POKEFISH.get(),
                    Items.SALMON, ModItems.RAW_POKEFISH.get(),
                    Items.MUTTON, ModItems.RAW_POKELAMB.get(),
                    Items.PORKCHOP, ModItems.RAW_POKEPORK.get()
            );
        }
        return replacements;
    }

    // 1. Replaces vanilla raw meats dropped by Cobblemon
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof ItemEntity itemEntity)) return;

        ItemStack stack = itemEntity.getItem();
        Item replacement = getReplacements().get(stack.getItem());
        if (replacement == null) return;

        boolean nearPokemon = !event.getLevel().getEntities(
                itemEntity,
                itemEntity.getBoundingBox().inflate(2.0),
                e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).equals(POKEMON_ID)
        ).isEmpty();

        if (nearPokemon) {
            itemEntity.setItem(new ItemStack(replacement, stack.getCount()));
        }
    }

    // 2. Drops 1-2 Bugmatter for Bug-types and 1-2 Plantmatter for Grass-types on KO
    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide()) return;

        Entity entity = event.getEntity();
        if (!BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(POKEMON_ID)) return;

        // Only trigger when the Pokémon actually died/fainted (ignore chunk unloading or despawning)
        if (!(entity instanceof LivingEntity living) || !living.isDeadOrDying()) return;

        Set<String> types = getPokemonTypes(entity);
        if (types.isEmpty()) return;

        if (types.contains("bug")) {
            int count = 1 + level.random.nextInt(2); // Random 1 - 2
            spawnDrop(level, entity, new ItemStack(ModItems.BUGMATTER.get(), count));
        }

        if (types.contains("grass")) {
            int count = 1 + level.random.nextInt(2); // Random 1 - 2
            spawnDrop(level, entity, new ItemStack(ModItems.PLANTMATTER.get(), count));
        }
    }

    private static void spawnDrop(Level level, Entity source, ItemStack stack) {
        ItemEntity drop = new ItemEntity(level, source.getX(), source.getY() + 0.25, source.getZ(), stack);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
    }

    private static Set<String> getPokemonTypes(Entity entity) {
        Set<String> result = new HashSet<>();
        try {
            Method getPokemon = entity.getClass().getMethod("getPokemon");
            Object pokemon = getPokemon.invoke(entity);

            Method getTypes = pokemon.getClass().getMethod("getTypes");
            Iterable<?> types = (Iterable<?>) getTypes.invoke(pokemon);

            for (Object type : types) {
                Method getName = type.getClass().getMethod("getName");
                String name = (String) getName.invoke(type);
                if (name != null) {
                    result.add(name.toLowerCase());
                }
            }
        } catch (Exception ignored) {
        }
        return result;
    }
}
