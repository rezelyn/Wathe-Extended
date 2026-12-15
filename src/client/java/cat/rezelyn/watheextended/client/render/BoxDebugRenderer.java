package cat.rezelyn.watheextended.client.render;

import cat.rezelyn.watheextended.api.MapVariables;
import cat.rezelyn.watheextended.client.WatheExtendedClientConfig;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.utils.TeleportationSlot;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.doctor4t.wathe.block_entity.DoorBlockEntity;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

// @todo: replace custom in world renderer with Veil
public final class BoxDebugRenderer {

    private static final float BEAM = 0.04f;
    private static final float SPAWN_BEAM = 0.012f;
    private static final double HIT_W = 0.3, HIT_H = 1.8;
    private static final Color RED = new Color(1.0f, 0.22f, 0.22f, 0.9f);
    private static final Color GREEN = new Color(0.22f, 1.0f, 0.22f, 0.9f);
    private static final Color BLUE = new Color(0.22f, 0.55f, 1.0f, 0.9f);
    private static final Color ORANGE = new Color(1.0f, 0.6f, 0.0f, 0.9f);
    private static final Color WHITE = new Color(1.0f, 1.0f, 1.0f, 0.4f);
    private static final Color CYAN = new Color(0.0f, 0.9f, 1.0f, 0.4f);

    private BoxDebugRenderer() {
    }

    static void onWorldRender(WorldRenderContext ctx) {
        boolean showBoxBoundaries = WatheExtendedClientConfig.SHOW_BOX_BOUNDARIES.get();
        boolean showRtpSlots = WatheExtendedClientConfig.SHOW_RTP_SLOTS.get();
        boolean showKeyAssignments = WatheExtendedClientConfig.SHOW_KEY_ASSIGNMENTS.get();
        boolean showSpawnPositions = WatheExtendedClientConfig.SHOW_SPAWN_POSITIONS.get();
        if (!(showBoxBoundaries || showRtpSlots || showKeyAssignments || showSpawnPositions)) return;

        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack matrix = ctx.matrixStack();
        if (client.world == null || client.player == null || matrix == null) return;

        Vec3d camera = ctx.camera().getPos();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();

        matrix.push();
        matrix.translate(-camera.x, -camera.y, -camera.z);

        if (showBoxBoundaries) renderAreas(client, matrix);
        if (showSpawnPositions) renderSpawns(client, ctx, matrix);
        if (showRtpSlots) renderSlots(client, ctx, matrix);
        if (showKeyAssignments) renderKeys(client, ctx, matrix);

        matrix.pop();
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void renderAreas(MinecraftClient client, MatrixStack matrix) {
        BufferBuilder buffer = beginFill();
        beams(matrix, buffer, MapVariables.getPlayArea(client.world), RED, BEAM);
        beams(matrix, buffer, MapVariables.getReadyArea(client.world), GREEN, BEAM);
        beams(matrix, buffer, MapVariables.getLobbyArea(client.world), BLUE, BEAM);
        flush(buffer);
    }

    private static void renderSpawns(MinecraftClient client, WorldRenderContext ctx, MatrixStack matrix) {
        var lobby = MapVariables.getSpawnPosition(client.world);
        var ready = MapVariables.getReadyAreaSpawnPosition(client.world);
        var spectator = MapVariables.getSpectatorSpawnPosition(client.world);

        List<Spawn> spawns = new ArrayList<>();
        if (lobby != null) spawns.add(new Spawn(lobby.pos, "Lobby Spawn", BLUE));
        if (ready != null) spawns.add(new Spawn(ready.pos, "Ready Area Spawn", GREEN));
        if (spectator != null) spawns.add(new Spawn(spectator.pos, "Spectator Spawn", ORANGE));
        if (spawns.isEmpty()) return;

        BufferBuilder buffer = beginFill();
        for (Spawn spawn : spawns) {
            Vec3d pos = spawn.pos();
            Box box = new Box(pos.x - 0.5, pos.y, pos.z - 0.5, pos.x + 0.5, pos.y + 1.0, pos.z + 0.5);
            fill(matrix, buffer, box, spawn.color().withAlpha(0.22f));
            beams(matrix, buffer, box, spawn.color(), SPAWN_BEAM);
        }

        RenderSystem.depthMask(false);
        flush(buffer);
        RenderSystem.depthMask(true);

        var text = client.getBufferBuilders().getEntityVertexConsumers();
        for (Spawn spawn : spawns) {
            label(
                    ctx,
                    matrix,
                    text,
                    spawn.pos().add(0, 1.6, 0),
                    Text.literal(spawn.label()),
                    spawn.color().rgb(),
                    TextRenderer.TextLayerType.SEE_THROUGH);
        }
        text.draw();
    }

    private static void renderSlots(MinecraftClient client, WorldRenderContext ctx, MatrixStack matrix) {
        var component = WatheExtendedWorldComponent.KEY.maybeGet(client.world);
        if (component.isEmpty()) return;
        var slots = component.get().getTeleportationSlots();
        if (slots.isEmpty()) return;

        double distance = Math.pow(client.options.getViewDistance().getValue() * 16.0, 2);
        Vec3d player = client.player.getPos();
        Matrix4f pose = matrix.peek().getPositionMatrix();

        RenderSystem.disableDepthTest();
        BufferBuilder lines = beginLines();
        var text = client.getBufferBuilders().getEntityVertexConsumers();

        for (var entry : slots.entrySet()) {
            TeleportationSlot slot = entry.getValue();
            if (player.squaredDistanceTo(slot.x, slot.y, slot.z) > distance) continue;

            outline(matrix, lines, new Box(slot.x - HIT_W, slot.y, slot.z - HIT_W, slot.x + HIT_W, slot.y + HIT_H, slot.z + HIT_W), WHITE);

            double yaw = Math.toRadians(slot.yaw), pitch = Math.toRadians(slot.pitch), cosP = Math.cos(pitch);
            float dx = (float) (-Math.sin(yaw) * cosP);
            float dy = (float) -Math.sin(pitch);
            float dz = (float) (Math.cos(yaw) * cosP);
            float ox = (float) slot.x, oy = (float) (slot.y + 1.62), oz = (float) slot.z;
            lines
                    .vertex(pose, ox, oy, oz)
                    .color(CYAN.r(), CYAN.g(), CYAN.b(), CYAN.a())
                    .normal(dx, dy, dz);
            lines
                    .vertex(pose, ox + dx * 2, oy + dy * 2, oz + dz * 2)
                    .color(CYAN.r(), CYAN.g(), CYAN.b(), CYAN.a())
                    .normal(dx, dy, dz);

            label(
                    ctx,
                    matrix,
                    text,
                    new Vec3d(slot.x, slot.y + HIT_H + 0.3, slot.z),
                    Text.literal("Slot #" + entry.getKey()),
                    0xFFFFFF,
                    TextRenderer.TextLayerType.SEE_THROUGH);
        }

        flush(lines);
        text.draw();
    }

    private static void renderKeys(MinecraftClient client, WorldRenderContext ctx, MatrixStack matrix) {
        int viewDist = client.options.getViewDistance().getValue();
        ChunkPos center = new ChunkPos(client.player.getBlockPos());

        RenderSystem.disableDepthTest();
        BufferBuilder lines = beginLines();
        var text = client.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer fill = text.getBuffer(RenderLayer.getDebugFilledBox());

        for (int cx = center.x - viewDist; cx <= center.x + viewDist; cx++) {
            for (int cz = center.z - viewDist; cz <= center.z + viewDist; cz++) {
                WorldChunk chunk = client.world.getChunkManager().getWorldChunk(cx, cz);
                if (chunk == null) continue;

                for (var blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof DoorBlockEntity door)) continue;
                    String keyName = door.getKeyName();
                    if (keyName == null || keyName.isEmpty()) continue;

                    BlockPos pos = blockEntity.getPos();
                    double x = pos.getX(), y = pos.getY(), z = pos.getZ();
                    Box box = client.world.getBlockState(pos).get(Properties.HORIZONTAL_FACING).getAxis()
                            == Direction.Axis.X
                            ? new Box(x + 6 / 16.0, y, z, x + 10 / 16.0, y + 2, z + 1)
                            : new Box(x, y, z + 6 / 16.0, x + 1, y + 2, z + 10 / 16.0);

                    outline(matrix, lines, box, ORANGE.withAlpha(1.0f));
                    stripFill(matrix, fill, box, ORANGE.withAlpha(0.25f));

                    Vec3d top = box.getCenter().withAxis(Direction.Axis.Y, box.maxY + 0.1);
                    label(
                            ctx,
                            matrix,
                            text,
                            top.add(0, 0.2, 0),
                            Text.literal(keyName).formatted(Formatting.BOLD),
                            0xFFAA00,
                            TextRenderer.TextLayerType.SEE_THROUGH);
                }
            }
        }

        flush(lines);
        text.draw();
    }

    private static BufferBuilder beginFill() {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        return Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
    }

    private static BufferBuilder beginLines() {
        RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
        RenderSystem.lineWidth(1.5f);
        return Tessellator.getInstance().begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);
    }

    private static void flush(BufferBuilder buf) {
        BuiltBuffer built = buf.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);
    }

    private static void fill(MatrixStack matrix, VertexConsumer vertex, Box box, Color color) {
        Matrix4f pos = matrix.peek().getPositionMatrix();
        float x0 = (float) box.minX, y0 = (float) box.minY, z0 = (float) box.minZ;
        float x1 = (float) box.maxX, y1 = (float) box.maxY, z1 = (float) box.maxZ;
        quad(vertex, pos, color, x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0); // -x
        quad(vertex, pos, color, x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1); // +x
        quad(vertex, pos, color, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0); // -y
        quad(vertex, pos, color, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1); // +y
        quad(vertex, pos, color, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0); // -z
        quad(vertex, pos, color, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1); // +z
    }

    private static void quad(
            VertexConsumer vertex,
            Matrix4f pos,
            Color color,
            float ax,
            float ay,
            float az,
            float bx,
            float by,
            float bz,
            float cx,
            float cy,
            float cz,
            float dx,
            float dy,
            float dz) {
        vertex.vertex(pos, ax, ay, az).color(color.r(), color.g(), color.b(), color.a());
        vertex.vertex(pos, bx, by, bz).color(color.r(), color.g(), color.b(), color.a());
        vertex.vertex(pos, cx, cy, cz).color(color.r(), color.g(), color.b(), color.a());
        vertex.vertex(pos, dx, dy, dz).color(color.r(), color.g(), color.b(), color.a());
    }

    private static void stripFill(MatrixStack matrix, VertexConsumer vertex, Box box, Color color) {
        WorldRenderer.renderFilledBox(
                matrix,
                vertex,
                box.minX,
                box.minY,
                box.minZ,
                box.maxX,
                box.maxY,
                box.maxZ,
                color.r(),
                color.g(),
                color.b(),
                color.a());
    }

    private static void outline(MatrixStack matrix, VertexConsumer vertex, Box box, Color color) {
        WorldRenderer.drawBox(
                matrix,
                vertex,
                box.minX,
                box.minY,
                box.minZ,
                box.maxX,
                box.maxY,
                box.maxZ,
                color.r(),
                color.g(),
                color.b(),
                color.a());
    }

    private static void beams(MatrixStack matrix, VertexConsumer vertex, Box box, Color color, double thickness) {
        if (box == null) return;

        double[] xs = {box.minX, box.maxX}, ys = {box.minY, box.maxY}, zs = {box.minZ, box.maxZ};
        for (double y : ys)
            for (double z : zs)
                fill(matrix, vertex, new Box(box.minX, y - thickness, z - thickness, box.maxX, y + thickness, z + thickness), color);
        for (double x : xs)
            for (double z : zs)
                fill(matrix, vertex, new Box(x - thickness, box.minY, z - thickness, x + thickness, box.maxY, z + thickness), color);
        for (double x : xs)
            for (double y : ys)
                fill(matrix, vertex, new Box(x - thickness, y - thickness, box.minZ, x + thickness, y + thickness, box.maxZ), color);
    }

    private static void label(
            WorldRenderContext ctx,
            MatrixStack matrix,
            VertexConsumerProvider vertex,
            Vec3d pos,
            Text text,
            int rgb,
            TextRenderer.TextLayerType layer) {
        TextRenderer Text = MinecraftClient.getInstance().textRenderer;
        matrix.push();
        matrix.translate(pos.x, pos.y, pos.z);
        matrix.multiply(ctx.camera().getRotation());
        matrix.scale(0.025f, -0.025f, 0.025f);
        Text.draw(
                text,
                -Text.getWidth(text) / 2f,
                0f,
                rgb,
                false,
                matrix.peek().getPositionMatrix(),
                vertex,
                layer,
                0,
                0xF000F0);
        matrix.pop();
    }

    private record Color(float r, float g, float b, float a) {
        Color withAlpha(float alpha) {
            return new Color(r, g, b, alpha);
        }

        int rgb() {
            return (Math.round(r * 255) << 16) | (Math.round(g * 255) << 8) | Math.round(b * 255);
        }
    }

    private record Spawn(Vec3d pos, String label, Color color) {
    }
}

// i hated it here