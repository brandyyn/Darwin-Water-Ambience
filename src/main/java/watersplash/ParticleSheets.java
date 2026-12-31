package watersplash;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

/** The 16x16 cell particle sheets, stitched into the item atlas so particles can share one draw. */
public class ParticleSheets {

	/** Width of a cell in icon units, slightly short so the next cell doesn't bleed in. */
	public static final double CELL = 0.999D;

	public static IIcon particles;
	public static IIcon splash;
	public static IIcon splashWLM;
	public static IIcon foam;

	@SubscribeEvent
	public void registerIcons(TextureStitchEvent.Pre event) {
		TextureMap map = event.map;
		if (map.getTextureType() != 1)
			return;

		particles = map.registerIcon(WATERMAIN.MODID + ":particles");
		splash = map.registerIcon(WATERMAIN.MODID + ":particles2");
		splashWLM = map.registerIcon(WATERMAIN.MODID + ":particlesWLM");
		foam = map.registerIcon(WATERMAIN.MODID + ":particlesFoam");
	}
}
