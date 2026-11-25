package mc.mod.meknt.misc;

import net.neoforged.neoforge.event.level.NoteBlockEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import mc.mod.meknt.MekNT;
import net.minecraft.core.BlockPos;

@EventBusSubscriber(modid = MekNT.MODID)
public class PsychoNoteEvent {
	@SuppressWarnings("null")
	@SubscribeEvent
	public static void onNoteBlockPlay(NoteBlockEvent.Play event) {
		LevelAccessor world = event.getLevel();
		if (world instanceof Level level) {
			BlockPos pos = event.getPos();
			BlockState belowState = level.getBlockState(pos.below());
			if (belowState.getBlock() instanceof InstrProv provider) {
				int note = event.getVanillaNoteId();
				float pitch = (float) Math.pow(2.0, (note - 12) / 12.0);
				level.playSound(null, pos, provider.instr().value(), SoundSource.RECORDS, 3.0F, pitch);
				if (world instanceof ServerLevel _level) {
					double d0 = (double) note / 24.0D;
					_level.sendParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 1, 0, 0, 0, d0);
				}
				event.setCanceled(true);
			}
		}
	}
}