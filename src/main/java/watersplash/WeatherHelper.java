package watersplash;

import java.util.List;
import java.util.Random;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.entity.EntityEvent.EntityConstructing;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import watersplash.particles.ParticleEffects;

public class WeatherHelper {

    private static Random random = new Random();
   
	@SubscribeEvent
    @SideOnly(Side.CLIENT)
	public void updateSplashParticlesForItems(ClientTickEvent event)
   {
		if (event.phase != Phase.END || !ConfigurationMoD.Enable_Splash_for_ITEMS
				|| ConfigurationMoD.SPLASH_MAXTRACKEDITEMS <= 0 || ConfigurationMoD.SPLASH_RENDER_DISTANCE <= 0)
			return;

		Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.isGamePaused())
            return;

		EntityClientPlayerMP e = mc.thePlayer;
		if (e != null && e.worldObj != null) {
			World world = e.worldObj;
			int r = 20;
			List items = world.getEntitiesWithinAABB(EntityItem.class, AxisAlignedBB.getBoundingBox(e.posX - r, e.posY - r, e.posZ - r, e.posX + r, e.posY + r, e.posZ + r));
			if (items != null && !items.isEmpty()) {
				double maxDistSq = ConfigurationMoD.SPLASH_RENDER_DISTANCE * ConfigurationMoD.SPLASH_RENDER_DISTANCE;
				int limit = Math.min(items.size(), ConfigurationMoD.SPLASH_MAXTRACKEDITEMS);
				for (int i = 0; i < limit; ++i) {
					Entity item = (Entity) items.get(i);
					if (item.getDistanceSqToEntity(e) < maxDistSq) {
						EntityRainProperties props = EntityRainProperties.get(item);
						if (props != null) {
							props.updateWaterLogic();
						}
					}
				}
			}
		}
   }

	@SubscribeEvent
   @SideOnly(Side.CLIENT)
	public void updateSplashParticlesForLiving(LivingUpdateEvent event) {
		Entity entity = event.entity;
		if (entity == null || entity.worldObj == null || !entity.worldObj.isRemote) {
			return;
		}
		if (!ConfigurationMoD.Enable_Splash_for_ENTITYS || ConfigurationMoD.SPLASH_RENDER_DISTANCE <= 0) {
			return;
		}
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (player == null) {
			return;
		}
		double maxDistSq = ConfigurationMoD.SPLASH_RENDER_DISTANCE * ConfigurationMoD.SPLASH_RENDER_DISTANCE;
		if (entity.getDistanceSqToEntity(player) < maxDistSq) {
			EntityRainProperties props = EntityRainProperties.get(entity);
			if (props != null) {
				props.updateWaterLogic();
			}
		}
	}

	@SubscribeEvent
   @SideOnly(Side.CLIENT)
	public void updateSplashParticlesForLiving(EntityJoinWorldEvent event) {
		if( event.entity.worldObj.isRemote) {	
			if(event.entity instanceof EntityPlayer) {
				if(EntityRainProperties.get((Entity) event.entity) == null) {
					if(ConfigurationMoD.Enable_Splash_for_ENTITYS)
						EntityRainProperties.register((EntityPlayer)event.entity);
					
				}		
			}		
		}
	}
	
	@SubscribeEvent
    @SideOnly(Side.CLIENT)
	public void addRainParticles(EntityConstructing event)
   {
		if((event.entity instanceof EntityLiving) || event.entity instanceof EntityPlayer) {
			if(EntityRainProperties.get((Entity) event.entity) == null) {
				if(ConfigurationMoD.Enable_Splash_for_ENTITYS && event.entity instanceof EntityLiving)
					EntityRainProperties.register((Entity)event.entity);
				}
		}
	
		if((event.entity instanceof EntityItem)) {
			if(EntityRainProperties.get((EntityItem) event.entity) == null) {
				if(ConfigurationMoD.Enable_Splash_for_ITEMS && event.entity instanceof EntityItem) {
					
				EntityRainProperties.register((Entity)event.entity);
				}
			}
		}
   } 

	@SubscribeEvent
    @SideOnly(Side.CLIENT)
	public void addRainParticles(ClientTickEvent event)
    {
		if (event.phase != Phase.END || !ConfigurationMoD.Enable_Ripple)
			return;

		Minecraft mc = Minecraft.getMinecraft();
        if (mc.isGamePaused())
            return;

		EntityPlayer player = mc.thePlayer;
		World world = mc.theWorld;
		if (player != null && world != null) {
        float f = world.getRainStrength(1.0F);
        
        if (!mc.gameSettings.fancyGraphics)
        {
            f /= 2.0F;
        }

        if (f != 0.0F)
        {
            int x = MathHelper.floor_double(player.posX);
            int y = MathHelper.floor_double(player.posY);
            int z = MathHelper.floor_double(player.posZ);
            //range of particles
            byte b0 = (byte) ConfigurationMoD.RIPPLE_AREA_MODIFIER;
            //rarity of particles
            int i1 = (int)((15.0F*ConfigurationMoD.RIPPLE_RARITY_MODIFIER) * f * f);

            if (mc.gameSettings.particleSetting == 1)
            {
                i1 >>= 1;
            }
            else if (mc.gameSettings.particleSetting == 2)
            {
                i1 = 0;
            }

            for (int j1 = 0; j1 < i1; ++j1)
            {
                int k1 = x + this.random.nextInt(b0) - this.random.nextInt(b0);
                int l1 = z + this.random.nextInt(b0) - this.random.nextInt(b0);
                int i2 = world.getPrecipitationHeight(k1, l1);
                if (i2 <= y + b0 && i2 >= y - b0)
                {
                    Block block = world.getBlock(k1, i2 - 1, l1);
                    if (block.getMaterial() == Material.water)
                    {
                        BiomeGenBase biomegenbase = world.getBiomeGenForCoords(k1, l1);
                        if (biomegenbase.canSpawnLightningBolt() && biomegenbase.getFloatTemperature(k1, i2, l1) >= 0.15F)
                        {
                            float f1 = this.random.nextFloat();
                            float f2 = this.random.nextFloat();
                            ParticleEffects.spawnParticle("ParticleWaterRipple", (double)((float)k1 + f1), (double)((float)i2 - 0.1F) - block.getBlockBoundsMinY(), (double)((float)l1 + f2), 0.0D, 0.0D, 0.0D);
                        }
                    }
                }
            }
        }
		}
    }
}