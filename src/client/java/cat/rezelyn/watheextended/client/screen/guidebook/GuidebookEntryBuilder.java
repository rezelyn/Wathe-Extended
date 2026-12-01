package cat.rezelyn.watheextended.client.screen.guidebook;

import cat.rezelyn.watheextended.api.ModifiersDisplay;
import cat.rezelyn.watheextended.api.RolesDisplay;
import cat.rezelyn.watheextended.api.config.hml.ConfigHelper;
import cat.rezelyn.watheextended.client.render.icon.IconRenderer;
import dev.doctor4t.wathe.api.WatheRoles;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GuidebookEntryBuilder {

    /**
     * Roles & Modifiers that shouldn't appear in the Guidebook
     */
    private static final Set<String> DENYLIST = Set.of(
            "discovery_civilian",
            "loose_end",
            "secret_killer"
    );

    private static final int HEADER_COLOR = 0x9B8B6B;
    private static final int ENTRY_COLOR = 0x202020;

    private static final List<GuideSection> GUIDE_SECTIONS =
            List.of(
                    new GuideSection(
                            "gui.watheextended.guidebook.left_page.guide.section.overview",
                            HEADER_COLOR,
                            "question",
                            List.of(
                                    "overview",
                                    "sides",
                                    "round_flow",
                                    "voice_chat",
                                    "doors",
                                    "coins",
                                    "abilities",
                                    "bodies")
                    ),

                    new GuideSection(
                            "gui.watheextended.guidebook.left_page.guide.section.civilians",
                            WatheRoles.CIVILIAN.color(),
                            "civilian",
                            List.of(
                                    "mood",
                                    "vigilante",
                                    "civilian_tips",
                                    "poison_tip",
                                    "shootouts")
                    ),

                    new GuideSection(
                            "gui.watheextended.guidebook.left_page.guide.section.killers",
                            WatheRoles.KILLER.color(),
                            "killer",
                            List.of(
                                    "instinct",
                                    "killer_tips",
                                    "knife_tip",
                                    "lockpick_tip",
                                    "grenade_tip",
                                    "blackout_tip",
                                    "psycho_tip",
                                    "countering_grouping")
                    )
            );

    private GuidebookEntryBuilder() {
    }

    private static boolean isDenied(String id) {
        int colon = id.indexOf(':');
        String local = colon >= 0 ? id.substring(colon + 1) : id;
        return DENYLIST.contains(local);
    }

    public static GuidebookEntrySource Roles() {
        return GuidebookEntryBuilder::buildRoles;
    }

    public static GuidebookEntrySource Modifiers() {
        return GuidebookEntryBuilder::buildModifiers;
    }

    public static GuidebookEntrySource Guide() {
        return GuidebookEntryBuilder::buildGuide;
    }

    private static List<GuidebookEntry> buildRoles() {
        List<GuidebookEntry> list = new ArrayList<>();
        try {
            Map<String, RolesDisplay.RoleDisplay> roles = RolesDisplay.get();
            if (roles.isEmpty()) return list;

            List<RolesDisplay.RoleDisplay> killers = new ArrayList<>();
            List<RolesDisplay.RoleDisplay> innocents = new ArrayList<>();
            List<RolesDisplay.RoleDisplay> neutrals = new ArrayList<>();

            for (RolesDisplay.RoleDisplay display : roles.values()) {
                if (isDenied(display.id())) continue;

                switch (display.side()) {
                    case KILLER -> killers.add(display);
                    case INNOCENT -> innocents.add(display);
                    case NEUTRAL -> neutrals.add(display);
                }
            }

            record Group(
                    String headerKey,
                    int headerColor,
                    String iconName,
                    List<RolesDisplay.RoleDisplay> entries) {
            }

            List<Group> groups =
                    List.of(
                            new Group(
                                    "gui.watheextended.guidebook.left_page.roles.side.killer",
                                    WatheRoles.KILLER.color(),
                                    "killer",
                                    killers),
                            new Group(
                                    "gui.watheextended.guidebook.left_page.roles.side.civilian",
                                    WatheRoles.CIVILIAN.color(),
                                    "civilian",
                                    innocents),
                            new Group(
                                    "gui.watheextended.guidebook.left_page.roles.side.neutral",
                                    0xDE6F00,
                                    "neutral",
                                    neutrals));

            boolean first = true;

            for (Group group : groups) {
                if (group.entries().isEmpty()) continue;
                if (!first) list.add(GuidebookEntry.spacer());

                first = false;

                int color = group.headerColor();
                Text text = IconRenderer.Glyph(group.iconName())
                        .copy()
                        .append(Text.literal(" ")
                                .styled(style -> style.withFont(null).withColor(color)))
                        .append(Text.translatable(group.headerKey())
                                .styled(style -> style.withBold(true).withColor(color)));

                list.add(GuidebookEntry.header(text, color));
                for (RolesDisplay.RoleDisplay display : group.entries()) {
                    String descKey = "gui.watheextended.guidebook.role.desc." + display.id().replace(":", ".");

                    boolean active = !ConfigHelper.getDisabledRoles().contains(display.id());
                    boolean killerSided = display.side() == RolesDisplay.Side.KILLER;

                    Text entryText = Text.empty()
                            .append(IconRenderer.Bool(active))
                            .append(" ")
                            .append(display.display().copy().styled(style -> style.withColor(display.color())));

                    list.add(GuidebookEntry.entry(
                            entryText,
                            display.color(),
                            display.id(),
                            descKey,
                            display.display(),
                            active,
                            killerSided)
                    );
                }
            }
        } catch (Throwable ignored) {
        }
        return list;
    }

    private static List<GuidebookEntry> buildModifiers() {
        List<GuidebookEntry> list = new ArrayList<>();
        try {
            Map<String, ModifiersDisplay.ModifierDisplay> modifiers = ModifiersDisplay.get();
            if (modifiers.isEmpty()) return list;

            for (ModifiersDisplay.ModifierDisplay display : modifiers.values()) {
                if (isDenied(display.id())) continue;

                String descKey = "gui.watheextended.guidebook.modifier.desc." + display.id().replace(":", ".");
                boolean active = !ConfigHelper.getDisabledModifiers().contains(display.id());

                Text text = Text.empty()
                        .append(IconRenderer.Bool(active))
                        .append(" ")
                        .append(display.display().copy().styled(style -> style.withColor(display.color())));

                list.add(GuidebookEntry.entry(
                        text,
                        display.color(),
                        display.id(),
                        descKey,
                        display.display(),
                        active)
                );
            }
        } catch (Throwable ignored) {
        }
        return list;
    }

    private static List<GuidebookEntry> buildGuide() {
        List<GuidebookEntry> list = new ArrayList<>();
        try {
            boolean first = true;

            for (GuideSection section : GUIDE_SECTIONS) {
                if (!first) list.add(GuidebookEntry.spacer());

                first = false;

                int color = section.headerColor();
                Text header = IconRenderer.Glyph(section.iconName())
                        .copy()
                        .append(Text.literal(" ")
                                .styled(style -> style.withFont(null).withColor(color)))
                        .append(Text.translatable(section.headerKey())
                                .styled(style -> style.withBold(true).withColor(color)));

                list.add(GuidebookEntry.header(header, color));

                for (String topic : section.topics()) {
                    Text title = Text.translatable("gui.watheextended.guidebook.guide.title." + topic);
                    String descKey = "gui.watheextended.guidebook.guide.desc." + topic;

                    Text text = title.copy().styled(style -> style.withColor(ENTRY_COLOR));

                    list.add(GuidebookEntry.entry(
                            text,
                            ENTRY_COLOR,
                            "guide:" + topic,
                            descKey,
                            title,
                            true)
                    );
                }
            }
        } catch (Throwable ignored) {
        }
        return list;
    }

    private record GuideSection(
            String headerKey, int headerColor, String iconName, List<String> topics) {
    }
}
