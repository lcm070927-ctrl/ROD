package com.example.rodthickness;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderFish;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.lwjgl.opengl.GL11;

/** 낚싯줄 굵기 모드: /rod 1~10 (파일 하나로 끝) */
@Mod(modid = "rodthickness", name = "RodThickness", version = "1.0", acceptedMinecraftVersions = "[1.8.9]")
public class RodThicknessMod {

    public static volatile int thickness = 1;
    private static Configuration config;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        config = new Configuration(e.getSuggestedConfigurationFile());
        thickness = config.getInt("thickness", "general", 1, 1, 10, "Fishing line thickness (1-10)");
        if (config.hasChanged()) config.save();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        RenderingRegistry.registerEntityRenderingHandler(EntityFishHook.class, new IRenderFactory<EntityFishHook>() {
            @Override
            public Render<? super EntityFishHook> createRenderFor(RenderManager manager) {
                return new ThickRenderFish(manager);
            }
        });
        ClientCommandHandler.instance.registerCommand(new RodCommand());
    }

    public static class ThickRenderFish extends RenderFish {
        public ThickRenderFish(RenderManager renderManager) {
            super(renderManager);
        }

        @Override
        public void doRender(EntityFishHook entity, double x, double y, double z, float entityYaw, float partialTicks) {
            GL11.glLineWidth((float) thickness);
            super.doRender(entity, x, y, z, entityYaw, partialTicks);
            GL11.glLineWidth(1.0F);
        }
    }

    public static class RodCommand extends CommandBase {
        @Override
        public String getCommandName() {
            return "rod";
        }

        @Override
        public String getCommandUsage(ICommandSender sender) {
            return "/rod <1-10>";
        }

        @Override
        public int getRequiredPermissionLevel() {
            return 0;
        }

        @Override
        public boolean canCommandSenderUseCommand(ICommandSender sender) {
            return true;
        }

        @Override
        public void processCommand(ICommandSender sender, String[] args) throws CommandException {
            if (args.length != 1) throw new WrongUsageException(getCommandUsage(sender));
            int level = parseInt(args[0], 1, 10);
            thickness = level;
            config.get("general", "thickness", 1).set(level);
            config.save();
            sender.addChatMessage(new ChatComponentText("\u00a7a[Rod] \u00a7f낚싯줄 굵기: " + level));
        }
    }
}
