package name.modid;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.item.Items;
import net.minecraft.text.*;
import net.minecraft.util.Formatting;
import net.minecraft.text.MutableText;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class BuymoreWalkingStickClient implements ClientModInitializer {
	private static MutableText displayText = null;
	private static MutableText promoText = null;
	private static long displayTime = 0;

	@Override
	public void onInitializeClient() {

		// Detect right-clicks on the client
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || client.world == null) return;

			boolean isPressed = GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;

			if (isPressed) {
				if (client.player.getOffHandStack().isOf(Items.STICK) || client.player.getMainHandStack().isOf(Items.STICK)) {
					HitResult hit = client.crosshairTarget;
					if (hit instanceof BlockHitResult bhr && hit.getType() == HitResult.Type.BLOCK) {

						//grab block info
						BlockState state = client.world.getBlockState(bhr.getBlockPos());
						String name = state.getBlock().getName().getString();
						int x = bhr.getBlockPos().getX();
						int y = bhr.getBlockPos().getY();
						int z = bhr.getBlockPos().getZ();

						//info text
						displayText =
								Text.literal(name)
										.setStyle(Style.EMPTY.withBold(true).withColor(state.getBlock().getDefaultMapColor().color))

										.append(Text.literal(" @ ")
												.setStyle(Style.EMPTY.withColor(Formatting.GRAY)))

										.append(Text.literal("(" + x + ", " + y + ", " + z + ")")
												.setStyle(Style.EMPTY.withColor(Formatting.LIGHT_PURPLE)));

						//advert text
						promoText = Text.literal("brought to you by ")
								.setStyle(Style.EMPTY.withItalic(true).withColor(Formatting.GRAY))

								.append(Text.literal("BUYMORE")
										.setStyle(Style.EMPTY.withItalic(true).withBold(true).withColor(Formatting.GOLD)));

						displayTime = System.currentTimeMillis();
					}
				}
			}
		});

		//Displays HUD info
		HudRenderCallback.EVENT.register((DrawContext context, RenderTickCounter tickCounter) -> {
			long timePassed = System.currentTimeMillis() - displayTime;

			//show the UI element if a block has been clicked recently
			if (timePassed < 3000) {
				MinecraftClient client = MinecraftClient.getInstance();
				TextRenderer textRenderer = client.textRenderer;

				VertexConsumerProvider.Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();

				context.drawText(
						textRenderer,
						displayText,
						context.getScaledWindowWidth() / 2 - textRenderer.getWidth(displayText) / 2,
						context.getScaledWindowHeight() * 13 / 16 - 12,
						0xFFFFFF,
						true
				);

				context.drawText(
						textRenderer,
						promoText,
						context.getScaledWindowWidth() / 2 - textRenderer.getWidth(promoText) / 2,
						context.getScaledWindowHeight() * 13 / 16,
						0xFFFFFF,
						true
				);

				immediate.draw(); // flush
			}
		});

	}
}


