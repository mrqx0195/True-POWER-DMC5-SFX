package net.mrqx.slashblade.sfx.dmc5.mixin;

import mods.flammpfeil.slashblade.registry.combo.ComboState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.Consumer;

@Mixin(ComboState.Builder.class)
public interface AccessorComboStateBuilder {
    @Accessor(value = "clickAction", remap = false)
    Consumer<LivingEntity> getClickAction();
}
