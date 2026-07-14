package net.mrqx.slashblade.sfx.dmc5.data.combo;

import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import net.minecraft.data.PackOutput;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;
import net.mrqx.truepower.registry.TruePowerComboStateRegistry;

import java.util.ArrayList;
import java.util.List;

public class Dmc5ComboSoundProvider extends AbstractComboSoundProvider {
    public Dmc5ComboSoundProvider(PackOutput output) {
        super(output, TruePowerDmc5Sfx.MODID);
    }
    
    @Override
    protected List<ComboSoundEntry> buildEntries() {
        List<ComboSoundEntry> list = new ArrayList<>();
        
        list.add(entry(ComboStateRegistry.COMBO_A1,
            tick(-1, Dmc5Sounds.YAMATO_WSH_SHEATH_01_BST)
        ));
        list.add(entry(ComboStateRegistry.COMBO_A2,
            tick(-1, Dmc5Sounds.YAMATO_WSH_SHEATH_03_BST)
        ));
        list.add(entry(ComboStateRegistry.COMBO_A3,
            tick(2, Dmc5Sounds.YAMATO_WSH_S_04),
            tick(3, Dmc5Sounds.SWING_GROWNDHIT_01),
            tick(6, Dmc5Sounds.YAMATO_WSH_S_02)
        ));
        list.add(entry(ComboStateRegistry.COMBO_A3_END2,
            tick(0, Dmc5Sounds.INTO_SHEATH_START_MVMT),
            frame(15, Dmc5Sounds.INTO_SHEATH_START_01)
        ));
        list.add(entry(ComboStateRegistry.COMBO_A3_END3,
            tick(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        list.add(entry(ComboStateRegistry.COMBO_A4,
            tick(8, Dmc5Sounds.YAMATO_WSH_S_03),
            tick(18, Dmc5Sounds.YAMATO_SINE_WAVE),
            frame(52, Dmc5Sounds.INTO_SHEATH_START_MVMT),
            frame(64, Dmc5Sounds.INTO_SHEATH_START_01)
        ));
        list.add(entry(ComboStateRegistry.COMBO_A4_END,
            tick(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        list.add(entry(ComboStateRegistry.COMBO_A4_EX,
            frame(10, Dmc5Sounds.YAMATO_WSH_S_02),
            frame(20, Dmc5Sounds.YAMATO_WSH_03),
            frame(22, Dmc5Sounds.YAMATO_WSH_5TH_WSH_ADD),
            frame(36, Dmc5Sounds.YAMATO_SINE_WAVE)
        ));
        list.add(entry(ComboStateRegistry.COMBO_A4_EX_END,
            frame(0, Dmc5Sounds.INTO_SHEATH_START_MVMT),
            frame(17, Dmc5Sounds.INTO_SHEATH_START_MVMT),
            frame(18, Dmc5Sounds.INTO_SHEATH_START_01)
        ));
        list.add(entry(ComboStateRegistry.COMBO_A4_EX_END2,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        list.add(entry(ComboStateRegistry.COMBO_A5,
            tick(15, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(17, Dmc5Sounds.YAMATO_WSH_S_03),
            tick(19, Dmc5Sounds.YAMATO_WSH_6TH_WSH_ADD),
            tick(39, Dmc5Sounds.YAMATO_SINE_WAVE),
            frame(81, Dmc5Sounds.INTO_SHEATH_START_MVMT),
            frame(96, Dmc5Sounds.INTO_SHEATH_START_01)
        ));
        list.add(entry(ComboStateRegistry.COMBO_A5_END,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_03)
        ));
        
        list.add(entry(ComboStateRegistry.COMBO_B1,
            frame(7, Dmc5Sounds.BATTOU_PRE_01),
            tick(7, Dmc5Sounds.YAMATO_WSH_01),
            tick(9, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(11, Dmc5Sounds.YAMATO_WSH_03),
            tick(12, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(14, Dmc5Sounds.YAMATO_WSH_03)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B2,
            tick(0, Dmc5Sounds.YAMATO_WSH_01),
            tick(2, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(4, Dmc5Sounds.YAMATO_WSH_03),
            tick(5, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(7, Dmc5Sounds.YAMATO_WSH_03)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B3,
            tick(0, Dmc5Sounds.YAMATO_WSH_01),
            tick(2, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(4, Dmc5Sounds.YAMATO_WSH_03),
            tick(5, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(7, Dmc5Sounds.YAMATO_WSH_03)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B4,
            tick(0, Dmc5Sounds.YAMATO_WSH_01),
            tick(2, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(4, Dmc5Sounds.YAMATO_WSH_03),
            tick(5, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(7, Dmc5Sounds.YAMATO_WSH_03)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B5,
            tick(0, Dmc5Sounds.YAMATO_WSH_01),
            tick(2, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(4, Dmc5Sounds.YAMATO_WSH_03),
            tick(5, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(7, Dmc5Sounds.YAMATO_WSH_03)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B6,
            tick(0, Dmc5Sounds.YAMATO_WSH_01),
            tick(2, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(4, Dmc5Sounds.YAMATO_WSH_03),
            tick(5, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(7, Dmc5Sounds.YAMATO_WSH_03)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B7,
            tick(0, Dmc5Sounds.YAMATO_WSH_01),
            tick(2, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(4, Dmc5Sounds.YAMATO_WSH_03),
            tick(5, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(7, Dmc5Sounds.YAMATO_WSH_03),
            tick(12, Dmc5Sounds.RENZAN_SAN_END_BST),
            frame(44, Dmc5Sounds.INTO_SHEATH_START_MVMT)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B1_END,
            tick(9, Dmc5Sounds.RENZAN_SAN_END_BST)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B1_END2,
            frame(10, Dmc5Sounds.INTO_SHEATH_START_MVMT)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B1_END3,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_02)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B_END,
            tick(9, Dmc5Sounds.RENZAN_SAN_END_BST)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B_END2,
            frame(10, Dmc5Sounds.INTO_SHEATH_START_MVMT)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B_END3,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_02)
        ));
        list.add(entry(ComboStateRegistry.COMBO_B7_END3,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_02)
        ));
        
        list.add(entry(ComboStateRegistry.COMBO_C,
            tick(2, Dmc5Sounds.UPPER_SLASH_01_BST),
            tick(5, Dmc5Sounds.YAMATO_WSH_S_02),
            frame(37, Dmc5Sounds.INTO_SHEATH_START_MVMT),
            frame(49, Dmc5Sounds.INTO_SHEATH_START_01)
        ));
        list.add(entry(ComboStateRegistry.COMBO_C_END,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        
        list.add(entry(ComboStateRegistry.AERIAL_RAVE_A1,
            frame(3, Dmc5Sounds.YAMATO_WSH_S_01)
        ));
        list.add(entry(ComboStateRegistry.AERIAL_RAVE_A1_END,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        list.add(entry(ComboStateRegistry.AERIAL_RAVE_A2,
            frame(3, Dmc5Sounds.YAMATO_WSH_S_02)
        ));
        list.add(entry(ComboStateRegistry.AERIAL_RAVE_A2_END2,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        list.add(entry(ComboStateRegistry.AERIAL_RAVE_A3,
            frame(7, Dmc5Sounds.YAMATO_WSH_S_03)
        ));
        list.add(entry(ComboStateRegistry.AERIAL_RAVE_B3_END,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        list.add(entry(ComboStateRegistry.AERIAL_RAVE_B3,
            frame(5, Dmc5Sounds.HISHOZAN_SAN_BST)
        ));
        list.add(entry(ComboStateRegistry.AERIAL_RAVE_B3_END,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        list.add(entry(ComboStateRegistry.AERIAL_RAVE_B4,
            tick(9, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(10, Dmc5Sounds.YAMATO_WSH_03)
        ));
        list.add(entry(ComboStateRegistry.AERIAL_RAVE_B4_END,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        
        list.add(entry(ComboStateRegistry.UPPERSLASH,
            frame(6, Dmc5Sounds.UPPER_SLASH_01_BST),
            frame(9, Dmc5Sounds.SWING_GROWNDHIT_02),
            frame(13, Dmc5Sounds.YAMATO_METAL_IMP_SHAVE_GND_S),
            frame(38, Dmc5Sounds.INTO_SHEATH_START_MVMT),
            frame(40, Dmc5Sounds.INTO_SHEATH_START_01)
        ));
        list.add(entry(ComboStateRegistry.UPPERSLASH_END,
            tick(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        list.add(entry(ComboStateRegistry.UPPERSLASH_JUMP,
            tick(0, Dmc5Sounds.YAMATO_METAL_IMP_SHAVE_GND_S),
            tick(0, Dmc5Sounds.YAMATO_WSH_ADD_02)
        ));
        list.add(entry(ComboStateRegistry.UPPERSLASH_JUMP_END,
            tick(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        
        list.add(entry(ComboStateRegistry.RAPID_SLASH,
            tick(1, Dmc5Sounds.SHIPPU_IAI_BST),
            tick(4, Dmc5Sounds.YAMATO_WSH_ADD_02),
            tick(10, Dmc5Sounds.YAMATO_SINE_WAVE)
        ));
        list.add(entry(ComboStateRegistry.RAPID_SLASH_END,
            frame(28, Dmc5Sounds.INTO_SHEATH_START_MVMT)
        ));
        list.add(entry(ComboStateRegistry.RAPID_SLASH_END2,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_02)
        ));
        
        list.add(entry(ComboStateRegistry.RISING_STAR,
            frame(0, Dmc5Sounds.YAMATO_WSH_02),
            frame(9, Dmc5Sounds.YAMATO_WSH_ADD_02),
            frame(15, Dmc5Sounds.YAMATO_WSH_03)
        ));
        list.add(entry(ComboStateRegistry.RISING_STAR_END,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_02)
        ));
        
        list.add(entry(ComboStateRegistry.AERIAL_CLEAVE,
            tick(-1, Dmc5Sounds.DIVING_SLASH_BST))
        );
        list.add(entry(ComboStateRegistry.AERIAL_CLEAVE_LOOP
        ));
        list.add(entry(ComboStateRegistry.AERIAL_CLEAVE_LANDING,
            frame(0, Dmc5Sounds.YAMATO_METAL_IMP_SHAVE_GND_M),
            frame(28, Dmc5Sounds.INTO_SHEATH_START_01)
        ));
        list.add(entry(ComboStateRegistry.AERIAL_CLEAVE_END,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_01)
        ));
        
        list.add(entry(TruePowerComboStateRegistry.VOID_SLASH,
            frame(9, Dmc5Sounds.SPEACE_SLASH_BST, 2.5f, 1),
            frame(26, Dmc5Sounds.YAMATO_WSH_SHEATH_03_BST),
            frame(50, Dmc5Sounds.SPEACE_SLASH_REVERSE_BST, 2.5f, 1),
            frame(61, Dmc5Sounds.INTO_SHEATH_START_MVMT),
            frame(66, Dmc5Sounds.INTO_SHEATH_START_01)
        ));
        
        list.add(entry(TruePowerComboStateRegistry.VOID_SLASH_SHEATH,
            frame(0, Dmc5Sounds.INTO_SHEATH_FIN_02)
        ));
        
        return list;
    }
    
    @Override
    public String getName() {
        return "Dmc5 Combo Sound Definitions";
    }
}
