package net.mrqx.slashblade.sfx.dmc5.data;

import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.SoundDefinition;
import net.minecraftforge.common.data.SoundDefinitionsProvider;
import net.mrqx.slashblade.sfx.dmc5.TruePowerDmc5Sfx;
import net.mrqx.slashblade.sfx.dmc5.registy.Dmc5Sounds;

public class ModSoundDefinitionsProvider extends SoundDefinitionsProvider {
    public ModSoundDefinitionsProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, TruePowerDmc5Sfx.MODID, helper);
    }
    
    @SuppressWarnings("DataFlowIssue")
    @Override
    public void registerSounds() {
        this.add(Dmc5Sounds.BATTOU_02_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".battou_02_bst")
            .with(sound("battou_02_bst")));
        this.add(Dmc5Sounds.BATTOU_PRE_01.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".battou_pre_01")
            .with(sound("battou_pre_01")));
        this.add(Dmc5Sounds.INTO_SHEATH_FIN_01.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".into_sheath_fin_01")
            .with(sound("into_sheath_fin_01")));
        this.add(Dmc5Sounds.INTO_SHEATH_FIN_02.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".into_sheath_fin_02")
            .with(sound("into_sheath_fin_02")));
        this.add(Dmc5Sounds.INTO_SHEATH_FIN_03.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".into_sheath_fin_03")
            .with(sound("into_sheath_fin_03")));
        this.add(Dmc5Sounds.INTO_SHEATH_START_01.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".into_sheath_start_01")
            .with(sound("into_sheath_start_01")));
        this.add(Dmc5Sounds.INTO_SHEATH_START_MVMT.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".into_sheath_start_mvmt")
            .with(sound("into_sheath_start_mvmt")));
        this.add(Dmc5Sounds.MVMT_01_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".mvmt_01_bst")
            .with(sound("mvmt_01_bst")));
        this.add(Dmc5Sounds.RENZAN_SAN_END_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".renzan_san_end_bst")
            .with(sound("renzan_san_end_bst")));
        this.add(Dmc5Sounds.SWING_GROWNDHIT_01.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".swing_growndhit_01")
            .with(sound("swing_growndhit_01")));
        this.add(Dmc5Sounds.SWING_GROWNDHIT_02.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".swing_growndhit_02")
            .with(sound("swing_growndhit_02")));
        this.add(Dmc5Sounds.UPPER_SLASH_01_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".upper_slash_01_bst")
            .with(sound("upper_slash_01_bst")));
        this.add(Dmc5Sounds.YAMATO_METAL_IMP_SHAVE_GND.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_metal_imp_shave_gnd")
            .with(sound("yamato_metal_imp_shave_gnd")));
        this.add(Dmc5Sounds.YAMATO_METAL_IMP_SHAVE_GND_M.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_metal_imp_shave_gnd_m")
            .with(sound("yamato_metal_imp_shave_gnd_m")));
        this.add(Dmc5Sounds.YAMATO_METAL_IMP_SHAVE_GND_S.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_metal_imp_shave_gnd_s")
            .with(sound("yamato_metal_imp_shave_gnd_s")));
        this.add(Dmc5Sounds.YAMATO_SINE_WAVE.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_sine_wave")
            .with(sound("yamato_sine_wave")));
        this.add(Dmc5Sounds.YAMATO_WSH_01.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_01")
            .with(sound("yamato_wsh_01")));
        this.add(Dmc5Sounds.YAMATO_WSH_02.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_02")
            .with(sound("yamato_wsh_02")));
        this.add(Dmc5Sounds.YAMATO_WSH_03.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_03")
            .with(sound("yamato_wsh_03")));
        this.add(Dmc5Sounds.YAMATO_WSH_5TH_WSH_ADD.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_5th_wsh_add")
            .with(sound("yamato_wsh_5th_wsh_add")));
        this.add(Dmc5Sounds.YAMATO_WSH_6TH_WSH_ADD.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_6th_wsh_add")
            .with(sound("yamato_wsh_6th_wsh_add")));
        this.add(Dmc5Sounds.YAMATO_WSH_ADD_01.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_add_01")
            .with(sound("yamato_wsh_add_01")));
        this.add(Dmc5Sounds.YAMATO_WSH_ADD_02.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_add_02")
            .with(sound("yamato_wsh_add_02")));
        this.add(Dmc5Sounds.YAMATO_WSH_S_01.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_s_01")
            .with(sound("yamato_wsh_s_01")));
        this.add(Dmc5Sounds.YAMATO_WSH_S_02.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_s_02")
            .with(sound("yamato_wsh_s_02")));
        this.add(Dmc5Sounds.YAMATO_WSH_S_03.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_s_03")
            .with(sound("yamato_wsh_s_03")));
        this.add(Dmc5Sounds.YAMATO_WSH_S_04.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_s_04")
            .with(sound("yamato_wsh_s_04")));
        this.add(Dmc5Sounds.YAMATO_WSH_SHEATH.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_sheath")
            .with(sound("yamato_wsh_sheath")));
        this.add(Dmc5Sounds.YAMATO_WSH_SHEATH_01_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_sheath_01_bst")
            .with(sound("yamato_wsh_sheath_01_bst")));
        this.add(Dmc5Sounds.YAMATO_WSH_SHEATH_02_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_sheath_02_bst")
            .with(sound("yamato_wsh_sheath_02_bst")));
        this.add(Dmc5Sounds.YAMATO_WSH_SHEATH_03_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_sheath_03_bst")
            .with(sound("yamato_wsh_sheath_03_bst")));
        this.add(Dmc5Sounds.YAMATO_WSH_STRONG_01.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_wsh_strong_01")
            .with(sound("yamato_wsh_strong_01")));
        this.add(Dmc5Sounds.DIVING_SLASH_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".diving_slash_bst")
            .with(sound("diving_slash_bst")));
        this.add(Dmc5Sounds.HISHOZAN_SAN_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".hishozan_san_bst")
            .with(sound("hishozan_san_bst")));
        this.add(Dmc5Sounds.SHIPPU_IAI_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".shippu_iai_bst")
            .with(sound("shippu_iai_bst")));
        this.add(Dmc5Sounds.SPEACE_SLASH_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".speace_slash_bst")
            .with(sound("speace_slash_bst")));
        this.add(Dmc5Sounds.SPEACE_SLASH_END_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".speace_slash_end_bst")
            .with(sound("speace_slash_end_bst")));
        this.add(Dmc5Sounds.SPEACE_SLASH_REVERSE_BST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".speace_slash_reverse_bst")
            .with(sound("speace_slash_reverse_bst")));
        this.add(Dmc5Sounds.YAMATO_IAI_WSH_01.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".yamato_iai_wsh_01")
            .with(sound("yamato_iai_wsh_01")));
        this.add(Dmc5Sounds.JUDGEMENT_CUT.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".judgement_cut")
            .with(sound("judgement_cut")));
        this.add(Dmc5Sounds.JUDGEMENT_CUT_EXTRA.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".judgement_cut_extra")
            .with(sound("judgement_cut_extra")));
        this.add(Dmc5Sounds.JUDGEMENT_CUT_JUST.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".judgement_cut_just")
            .with(sound("judgement_cut_just")));
        this.add(Dmc5Sounds.SA_CHARGED.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".sa_charged")
            .with(sound("sa_charged")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_SPIRAL_APPEAR.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_spiral_appear")
            .with(sound("summoned_sword_spiral_appear")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_SPIRAL_SHOOT.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_spiral_shoot")
            .with(sound("summoned_sword_spiral_shoot")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_SPIRAL_PAUSE.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_spiral_pause")
            .with(sound("summoned_sword_spiral_pause")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_SPIRAL_VANISH.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_spiral_vanish")
            .with(sound("summoned_sword_spiral_vanish")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_BLISTERING_APPEAR.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_blistering_appear")
            .with(sound("summoned_sword_blistering_appear")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_BLISTERING_SHOOT.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_blistering_shoot")
            .with(sound("summoned_sword_blistering_shoot")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_STORM_APPEAR.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_storm_appear")
            .with(sound("summoned_sword_storm_appear")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_STORM_SHOOT.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_storm_shoot")
            .with(sound("summoned_sword_storm_shoot")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_HEAVY_RAIN_APPEAR.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_heavy_rain_appear")
            .with(sound("summoned_sword_heavy_rain_appear")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_BREAK_HIT.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_break_hit")
            .with(sound("summoned_sword_break_hit")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_BREAK.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_break")
            .with(sound("summoned_sword_break")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_SHOOT.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_shoot")
            .with(sound("summoned_sword_shoot")));
        this.add(Dmc5Sounds.SUMMONED_SWORD_SHOOT2.getKey().location(), definition()
            .subtitle("subtitles." + TruePowerDmc5Sfx.MODID + ".summoned_sword_shoot2")
            .with(sound("summoned_sword_shoot2")));
    }
    
    protected static SoundDefinition.Sound sound(final String name) {
        return sound(TruePowerDmc5Sfx.prefix(name));
    }
}
