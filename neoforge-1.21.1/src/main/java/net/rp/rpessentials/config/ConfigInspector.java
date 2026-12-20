package net.rp.rpessentials.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.RpEssentials;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

public class ConfigInspector {

    public enum ValueType {
        BOOLEAN, INT, DOUBLE, LONG, STRING, LIST_STRING, LIST_INT, UNKNOWN
    }

    public record EntryData(
            String fullPath, String key, String comment, ValueType type,
            String currentValue, String defaultValue,
            boolean hasRange, double rangeMin, double rangeMax, boolean isSection,
            /** Hidden by the Simple display mode while it has its default value. */
            boolean advanced
    ) {
        public static EntryData section(String displayName, String pathKey) {
            return new EntryData(pathKey, displayName, "", ValueType.UNKNOWN,
                    "", "", false, 0, 0, true, false);
        }
    }

    public record FileInfo(String id, String displayName, int color, String mod, int modColor, Theme theme) {
        public FileInfo(String id, String displayName) { this(id, displayName, 0, "", 0, Theme.DEFAULT); }
    }

    private record ConfigClassInfo(String id, String displayName, int color, String mod, int modColor, Theme theme,
                                   Class<?> clazz, ModConfigSpec spec,
                                   java.util.function.Consumer<net.minecraft.server.MinecraftServer> onApplied) {
        ConfigClassInfo(String id, String displayName, Class<?> clazz, ModConfigSpec spec) {
            this(id, displayName, 0, "RpEssentials", 0xFFD700, Theme.DEFAULT, clazz, spec, null);
        }
    }

    private static final List<ConfigClassInfo> CONFIGS = List.of(
            new ConfigClassInfo("modules",     "Modules",     ModulesConfig.class,       ModulesConfig.SPEC),
            new ConfigClassInfo("core",        "Core",        RpEssentialsConfig.class, RpEssentialsConfig.SPEC),
            new ConfigClassInfo("chat",        "Chat",        ChatConfig.class,          ChatConfig.SPEC),
            new ConfigClassInfo("schedule",    "Schedule",    ScheduleConfig.class,      ScheduleConfig.SPEC),
            new ConfigClassInfo("moderation",  "Moderation",  ModerationConfig.class,    ModerationConfig.SPEC),
            new ConfigClassInfo("professions", "Professions", ProfessionConfig.class,    ProfessionConfig.SPEC),
            new ConfigClassInfo("messages",    "Messages",    MessagesConfig.class,      MessagesConfig.SPEC),
            new ConfigClassInfo("rp",    "RP",                RpConfig.class,            RpConfig.SPEC)
    );

    private static final List<ConfigClassInfo> EXTERNAL = new java.util.concurrent.CopyOnWriteArrayList<>();

    public record Theme(int accent, int section, int title) {
        public static final Theme DEFAULT = new Theme(0, 0, 0);
    }

    public static void register(String id, String displayName, int color, Class<?> clazz, ModConfigSpec spec,
                                java.util.function.Consumer<net.minecraft.server.MinecraftServer> onApplied) {
        register("Other", 0xAAAAAA, id, displayName, color, Theme.DEFAULT, clazz, spec, onApplied);
    }

    public static void register(String mod, int modColor, String id, String displayName, int color, Theme theme,
                                Class<?> clazz, ModConfigSpec spec,
                                java.util.function.Consumer<net.minecraft.server.MinecraftServer> onApplied) {
        EXTERNAL.removeIf(c -> c.id().equals(id));
        EXTERNAL.add(new ConfigClassInfo(id, displayName, color, mod, modColor, theme, clazz, spec, onApplied));
    }

    private static List<ConfigClassInfo> all() {
        List<ConfigClassInfo> out = new ArrayList<>(CONFIGS);
        out.addAll(EXTERNAL);
        return out;
    }

    private static final Map<Class<?>, Map<String, ModConfigSpec.ConfigValue<?>>> VALUE_MAP_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    // =========================================================================
    // PUBLIC API
    // =========================================================================
    public static List<FileInfo> getFileInfos() {
        return all().stream()
                .map(c -> new FileInfo(c.id(), c.displayName(),
                        // Professions turned off: the file is greyed out.
                        isDisabledProfessions(c.id()) ? 0x666666 : c.color(), c.mod(), c.modColor(), c.theme()))
                .toList();
    }

    private static ConfigClassInfo info(String fileId) {
        for (ConfigClassInfo c : CONFIGS) if (c.id().equals(fileId)) return c;
        for (ConfigClassInfo c : EXTERNAL) if (c.id().equals(fileId)) return c;
        return null;
    }

    /** Every option, whoever looks (server side use only). */
    public static List<EntryData> getEntries(String fileId) {
        ConfigClassInfo info = info(fileId);
        return info == null ? List.of() : inspect(info, null);
    }

    /** The option at {@code path} in the file {@code fileId}, null when unknown. */
    public static ModConfigSpec.ConfigValue<?> option(String fileId, String path) {
        ConfigClassInfo info = info(fileId);
        return info == null || path == null ? null : buildValueMap(info.clazz()).get(path);
    }

    /** Spec of a file, null when unknown. */
    public static ModConfigSpec specOf(String fileId) {
        ConfigClassInfo info = info(fileId);
        return info == null ? null : info.spec();
    }

    public static int applyAndSave(String fileId, Map<String, String> changes) {
        ConfigClassInfo info = info(fileId);
        if (info == null) return 0;

        Map<String, ModConfigSpec.ConfigValue<?>> valueMap = buildValueMap(info.clazz());

        // Pré-calcul des entryData pour la validation de range
        Map<String, EntryData> entryDataMap = getEntries(fileId).stream()
                .filter(e -> !e.isSection())
                .collect(java.util.stream.Collectors.toMap(EntryData::fullPath, e -> e));

        int applied = 0;

        for (Map.Entry<String, String> change : changes.entrySet()) {
            ModConfigSpec.ConfigValue<?> cv = valueMap.get(change.getKey());
            if (cv == null) {
                RpEssentials.LOGGER.warn("[ConfigInspector] Unknown path '{}' in file '{}'",
                        change.getKey(), fileId);
                continue;
            }

            EntryData entry = entryDataMap.get(change.getKey());
            if (entry != null && entry.hasRange()) {
                try {
                    double val = Double.parseDouble(change.getValue().trim());
                    if (val < entry.rangeMin() || val > entry.rangeMax()) {
                        RpEssentials.LOGGER.warn("[ConfigInspector] Value {} out of range [{}, {}] for '{}'",
                                val, entry.rangeMin(), entry.rangeMax(), change.getKey());
                        continue;
                    }
                } catch (NumberFormatException e) {
                    RpEssentials.LOGGER.warn("[ConfigInspector] Invalid numeric value '{}' for '{}'",
                            change.getValue(), change.getKey());
                    continue;
                }
            }

            ValueType type = detectType(cv);
            if (applyValue(cv, type, change.getValue())) applied++;
        }

        if (applied > 0) {
            try { info.spec().save(); }
            catch (Exception e) {
                RpEssentials.LOGGER.error("[ConfigInspector] Failed to save spec '{}': {}", fileId, e.getMessage());
            }
            if (info.onApplied() != null) {
                net.minecraft.server.MinecraftServer server =
                        net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
                if (server != null) {
                    try { info.onApplied().accept(server); }
                    catch (Exception e) {
                        RpEssentials.LOGGER.error("[ConfigInspector] Callback failed for '{}': {}", fileId, e.getMessage());
                    }
                }
            }
        }
        return applied;
    }

    // =========================================================================
    // INTROSPECTION
    // =========================================================================
    /** What never changes in an option: read by reflection once per file. */
    private record Option(ModConfigSpec.ConfigValue<?> value, String fullPath, String key, String section, String sectionName,
                          String comment, String defaultValue, double[] range) {}

    private static final Map<Class<?>, List<Option>> OPTIONS_CACHE = new java.util.concurrent.ConcurrentHashMap<>();

    private static List<Option> options(ConfigClassInfo info) {
        return OPTIONS_CACHE.computeIfAbsent(info.clazz(), k -> {
            // One block per section, like in the file, wherever the field of an option is declared.
            Map<String, List<Option>> sections = new LinkedHashMap<>();
            for (ModConfigSpec.ConfigValue<?> cv : buildValueMap(info.clazz()).values()) {
                List<String> path = cv.getPath();
                if (path.isEmpty()) continue;
                Object vs = getValueSpecObj(info.spec(), path);
                boolean inSection = path.size() > 1;
                String section = inSection ? String.join(".", path.subList(0, path.size() - 1)) : "";
                sections.computeIfAbsent(section, s -> new ArrayList<>()).add(new Option(cv, String.join(".", path), path.get(path.size() - 1),
                        section,
                        inSection ? path.get(path.size() - 2) : "",
                        extractComment(vs), extractDefault(vs, ValueType.UNKNOWN), extractRange(cv, vs)));
            }
            List<Option> out = new ArrayList<>();
            sections.values().forEach(out::addAll);
            return List.copyOf(out);
        });
    }

    /** Entries of a file, with their sections; {@code shown} = which options (null = all). */
    private static List<EntryData> inspect(ConfigClassInfo info, java.util.function.Predicate<Option> shown) {
        List<EntryData> entries     = new ArrayList<>();
        String          lastSection = null;
        for (Option o : options(info)) {
            if (shown != null && !shown.test(o)) continue;
            if (!o.section().equals(lastSection)) {
                if (!o.section().isEmpty()) entries.add(EntryData.section(o.sectionName(), o.section()));
                lastSection = o.section();
            }
            ValueType type = detectType(o.value());
            double[] range = o.range();
            entries.add(new EntryData(o.fullPath(), o.key(), o.comment(), type, serialize(o.value().get(), type),
                    o.defaultValue(), range != null, range != null ? range[0] : 0, range != null ? range[1] : 0, false,
                    ConfigAccess.isAdvanced(info.spec(), o.value())));
        }
        return entries;
    }

    static Map<String, ModConfigSpec.ConfigValue<?>> buildValueMap(Class<?> clazz) {
        return VALUE_MAP_CACHE.computeIfAbsent(clazz, c -> {
            Map<String, ModConfigSpec.ConfigValue<?>> map = new LinkedHashMap<>();
            for (Field field : c.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) continue;
                if (!ModConfigSpec.ConfigValue.class.isAssignableFrom(field.getType())) continue;
                try {
                    field.setAccessible(true);
                    ModConfigSpec.ConfigValue<?> cv = (ModConfigSpec.ConfigValue<?>) field.get(null);
                    if (cv == null) continue;
                    map.put(String.join(".", cv.getPath()), cv);
                } catch (Exception ignored) {}
            }
            return map;
        });
    }

    // =========================================================================
    // VALUE SPEC ACCESS
    // =========================================================================
    /**
     * Retrieves the NeoForge ValueSpec stored inside ModConfigSpec for the given path.
     * -
     * ModConfigSpec extends Night Config's UnmodifiableConfig.
     * The Builder stores ValueSpec objects as leaves of the spec config tree.
     * So ((UnmodifiableConfig) spec).get(path) returns the ValueSpec.
     * -
     * Three strategies tried in order:
     *   1. Cast to UnmodifiableConfig and call get(path)          [NeoForge 21.1 primary]
     *   2. Reflect on fields of ModConfigSpec looking for a Map   [fallback]
     *   3. Scan UnmodifiableConfig sub-fields                     [fallback]
     */
    private static Object getValueSpecObj(ModConfigSpec spec, List<String> path) {
        // Strategy 1 — Night Config UnmodifiableConfig.get(List<String>)
        try {
            Object result = ((UnmodifiableConfig) spec).get(path);
            if (result != null && isValueSpec(result)) return result;
        } catch (Exception ignored) {}

        // Strategy 2 — reflect on Map fields of ModConfigSpec
        Object fromMap = getValueSpecViaMapField(spec, path);
        if (fromMap != null) return fromMap;

        // Strategy 3 — scan UnmodifiableConfig sub-fields (some NeoForge builds
        //               keep the ValueSpec in a nested "spec" UnmodifiableConfig)
        try {
            for (Field f : getAllFields(spec.getClass())) {
                f.setAccessible(true);
                Object val = f.get(spec);
                if (val instanceof UnmodifiableConfig subCfg && val != spec) {
                    try {
                        Object result = subCfg.get(path);
                        if (result != null && isValueSpec(result)) return result;
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}

        return null;
    }

    /** True if obj has a public getComment() method (i.e. looks like a NeoForge ValueSpec). */
    private static boolean isValueSpec(Object obj) {
        if (obj == null) return false;
        try { obj.getClass().getMethod("getComment"); return true; }
        catch (NoSuchMethodException e) { return false; }
    }

    /** Walk all fields (including superclass) looking for a Map<List,ValueSpec>. */
    private static Object getValueSpecViaMapField(ModConfigSpec spec, List<String> path) {
        for (Field f : getAllFields(spec.getClass())) {
            try {
                f.setAccessible(true);
                Object val = f.get(spec);
                if (!(val instanceof Map<?, ?> map)) continue;
                Object candidate = map.get(path);
                if (candidate != null && isValueSpec(candidate)) return candidate;
            } catch (Exception ignored) {}
        }
        return null;
    }

    // =========================================================================
    // TYPE DETECTION
    // =========================================================================

    public static ValueType detectType(ModConfigSpec.ConfigValue<?> cv) {
        if (cv instanceof ModConfigSpec.BooleanValue) return ValueType.BOOLEAN;
        if (cv instanceof ModConfigSpec.IntValue)     return ValueType.INT;
        if (cv instanceof ModConfigSpec.LongValue)    return ValueType.LONG;
        if (cv instanceof ModConfigSpec.DoubleValue)  return ValueType.DOUBLE;

        Object val;
        try { val = cv.get(); } catch (Exception e) { return ValueType.UNKNOWN; }

        if (val instanceof List<?> list) {
            if (list.isEmpty()) return ValueType.LIST_STRING;
            return (list.get(0) instanceof Number) ? ValueType.LIST_INT : ValueType.LIST_STRING;
        }
        if (val instanceof String || val instanceof Enum<?>) return ValueType.STRING;
        return ValueType.UNKNOWN;
    }

    // =========================================================================
    // SPEC FIELD EXTRACTION (reflection on ValueSpec)
    // =========================================================================
    private static String extractComment(Object vs) {
        if (vs == null) return "";
        // getComment() is public on NeoForge ValueSpec
        try {
            Object r = vs.getClass().getMethod("getComment").invoke(vs);
            return r instanceof String s ? s : "";
        } catch (NoSuchMethodException e) {
            // Older build: field named "comment"
            return getStringField(vs, "comment");
        } catch (Exception e) {
            return "";
        }
    }

    private static String extractDefault(Object vs, ValueType type) {
        if (vs == null) return "";
        // Strategy A: getDefault()
        try {
            Object def = vs.getClass().getMethod("getDefault").invoke(vs);
            return def != null ? serialize(def, type) : "";
        } catch (NoSuchMethodException ignored) {}
        // Strategy B: field named "_default" or "default" (Java doesn't allow "default" as field name,
        //              NeoForge uses "_default" or similar)
        catch (Exception ignored) {}
        for (String name : new String[]{"_default", "defaultSupplier", "supplier"}) {
            Object f = getFieldValue(vs, name);
            if (f instanceof java.util.function.Supplier<?> sup) {
                try {
                    Object def = sup.get();
                    return def != null ? serialize(def, type) : "";
                } catch (Exception ignored2) {}
            } else if (f != null) {
                return serialize(f, type);
            }
        }
        return "";
    }

    /**
     * Tries to extract numeric [min, max] from the ValueSpec.
     * NeoForge 21.1 ValueSpec.getRange() → net.neoforged.neoforge.common.ModConfigSpec.Range
     * Range.getMin() / Range.getMax() return Comparable.
     */
    private static double[] extractRange(ModConfigSpec.ConfigValue<?> cv, Object vs) {
        if (!(cv instanceof ModConfigSpec.IntValue)
                && !(cv instanceof ModConfigSpec.DoubleValue)
                && !(cv instanceof ModConfigSpec.LongValue)) return null;
        if (vs == null) return null;

        // Strategy A: getRange()
        try {
            Object range = vs.getClass().getMethod("getRange").invoke(vs);
            if (range != null) return extractMinMax(range);
        } catch (NoSuchMethodException e) {
            // Strategy B: field named "range"
            Object rangeField = getFieldValue(vs, "range");
            if (rangeField != null) return extractMinMax(rangeField);
        } catch (Exception ignored) {}

        return null;
    }

    private static double[] extractMinMax(Object range) {
        if (range == null) return null;
        try {
            Object min = range.getClass().getMethod("getMin").invoke(range);
            Object max = range.getClass().getMethod("getMax").invoke(range);
            if (min instanceof Number mn && max instanceof Number mx)
                return new double[]{mn.doubleValue(), mx.doubleValue()};
        } catch (Exception ignored) {}
        return null;
    }

    // =========================================================================
    // SERIALIZATION / DESERIALIZATION
    // =========================================================================
    public static String serialize(Object value, ValueType type) {
        if (value == null) return "";
        // Texts on several lines are read back from the file with Windows line ends: same text as the default one.
        if (value instanceof String str) return str.replace("\r\n", "\n");
        if (value instanceof List<?> list)
            return list.stream()
                    .map(Object::toString)
                    .reduce((a, b) -> a + "\n" + b)
                    .orElse("");
        return value.toString();
    }

    public static String serialize(Object value) { return serialize(value, ValueType.UNKNOWN); }

    //#if forge
    //? /** Rules of an option (Forge 1.20.1 has no ConfigValue.getSpec()). */
    //? private static ForgeConfigSpec.ValueSpec valueSpec(ForgeConfigSpec.ConfigValue<?> cv) {
        //? try {
            //? java.lang.reflect.Field f = ForgeConfigSpec.ConfigValue.class.getDeclaredField("spec");
            //? f.setAccessible(true);
            //? ForgeConfigSpec owner = (ForgeConfigSpec) f.get(cv);
            //? if (owner == null) return null;
            //? Object o = owner.getSpec().get(cv.getPath());
            //? return o instanceof ForgeConfigSpec.ValueSpec v ? v : null;
        //? } catch (ReflectiveOperationException | RuntimeException e) {
            //? return null;
        //? }
    //? }
//?
    //#else
    //#endif
    @SuppressWarnings("unchecked")
    public static boolean applyValue(ModConfigSpec.ConfigValue<?> cv, ValueType type, String raw) {
        try {
            Object parsed = parseValue(type, raw);
            if (parsed == null) return false;
            // Fixed choices (display mode): the word becomes the constant, a wrong word is refused.
            if (cv.getDefault() instanceof Enum<?> def) {
                parsed = enumConstant(def.getDeclaringClass(), raw.trim());
                if (parsed == null) return false;
            }
            // The option's own rules (allowed words, list element checks...), not only the range.
            //#if forge
            //? ForgeConfigSpec.ValueSpec spec = valueSpec(cv);
            //#else
            var spec = cv.getSpec();
            //#endif
            if (spec != null && !spec.test(parsed)) {
                RpEssentials.LOGGER.warn("[ConfigInspector] Value '{}' refused by the rules of '{}'", raw, String.join(".", cv.getPath()));
                return false;
            }
            // Words-only options (display modes, forceState...): a typo is refused here, never saved.
            if (parsed instanceof String str && ConfigRules.problem(cv, str) != null) {
                RpEssentials.LOGGER.warn("[ConfigInspector] Value '{}' refused by the rules of '{}'", raw, String.join(".", cv.getPath()));
                return false;
            }
            ((ModConfigSpec.ConfigValue<Object>) cv).set(parsed);
            return true;
        } catch (Exception e) {
            RpEssentials.LOGGER.warn("[ConfigInspector] Cannot apply '{}' as {}: {}", raw, type, e.getMessage());
            return false;
        }
    }

    private static Object enumConstant(Class<?> type, String word) {
        for (Object c : type.getEnumConstants()) if (((Enum<?>) c).name().equalsIgnoreCase(word)) return c;
        return null;
    }

    public static Object parseValue(ValueType type, String raw) {
        if (raw == null) return null;
        return switch (type) {
            case BOOLEAN     -> {
                // Only true / false: "yes" or a typo must not silently become false.
                String b = raw.trim().toLowerCase(java.util.Locale.ROOT);
                yield b.equals("true") ? Boolean.TRUE : b.equals("false") ? Boolean.FALSE : null;
            }
            case INT         -> Integer.parseInt(raw.trim());
            case LONG        -> Long.parseLong(raw.trim());
            case DOUBLE      -> Double.parseDouble(raw.trim());
            case STRING      -> raw;
            case LIST_STRING -> {
                List<String> out = new ArrayList<>();
                for (String s : raw.split("\n")) {
                    String t = s.trim();
                    if (!t.isEmpty()) out.add(t);
                }
                yield out;
            }
            case LIST_INT -> {
                List<Integer> out = new ArrayList<>();
                for (String s : raw.split("[\\n,]")) {
                    String t = s.trim();
                    if (!t.isEmpty()) out.add(Integer.parseInt(t));
                }
                yield out;
            }
            default -> raw;
        };
    }

    /** The value, or stars when the option is a secret. */
    public static String mask(String key, String value) {
        return ConfigAccess.isSecretKey(key) && value != null && !value.isEmpty() ? "********" : value;
    }

    /** True for the professions file while the profession system is turned off. */
    private static boolean isDisabledProfessions(String fileId) {
        return "professions".equals(fileId) && !ProfessionConfig.enabled();
    }

    /** Options of other mods that look like commands or secrets: sensitive too. */
    private static final java.util.regex.Pattern EXTERNAL_SENSITIVE =
            java.util.regex.Pattern.compile("(?i).*(command|token|secret|password|webhook|api_?key).*");

    private static boolean externalSensitive(ConfigClassInfo info, Option o) {
        if (CONFIGS.contains(info) || !EXTERNAL_SENSITIVE.matcher(o.key()).matches()) return false;
        ValueType type = detectType(o.value());
        return type == ValueType.STRING || type == ValueType.LIST_STRING;
    }

    private static boolean visible(ConfigClassInfo info, Option o, java.util.function.Predicate<RpPerm> has) {
        // A module that is off: its options are hidden (kept, they come back with it).
        if (!net.rp.rpessentials.module.ModuleOptions.shown(info.id(), o.fullPath())) return false;
        if (isDisabledProfessions(info.id()) && !o.key().equals(ProfessionConfig.ENABLE_KEY)) {
            // Only the switch is left (with its section), so the system can be turned on again.
            return false;
        }
        if (!ConfigAccess.visible(info.spec(), o.value(), has)) return false;
        return !externalSensitive(info, o) || has.test(RpPerm.CONFIG_SENSITIVE);
    }

    /** Options of a file that someone may see and change; {@code has} = their permission nodes. */
    public static List<EntryData> getEntries(String fileId, java.util.function.Predicate<RpPerm> has) {
        ConfigClassInfo info = info(fileId);
        return info == null ? List.of() : inspect(info, o -> visible(info, o, has));
    }

    /** True when someone may change at least one option of the file. */
    public static boolean anyVisible(String fileId, java.util.function.Predicate<RpPerm> has) {
        ConfigClassInfo info = info(fileId);
        if (info == null) return false;
        for (Option o : options(info)) if (visible(info, o, has)) return true;
        return false;
    }

    /** True when not every staff member may see this option. */
    public static boolean isRestricted(String fileId, String fullPath) {
        ConfigClassInfo info = info(fileId);
        if (info == null) return false;
        for (Option o : options(info)) {
            if (o.fullPath().equals(fullPath)) return ConfigAccess.restricted(info.spec(), o.value()) || externalSensitive(info, o);
        }
        return false;
    }

    /** Paths of a file that someone may see and change, without reading the values. */
    public static Set<String> visiblePaths(String fileId, java.util.function.Predicate<RpPerm> has) {
        ConfigClassInfo info = info(fileId);
        if (info == null) return Set.of();
        Set<String> out = new HashSet<>();
        for (Option o : options(info)) if (visible(info, o, has)) out.add(o.fullPath());
        return out;
    }

    // =========================================================================
    // REFLECTION UTILITIES
    // =========================================================================
    /** Returns all declared fields of a class and all its superclasses. */
    private static List<Field> getAllFields(Class<?> cls) {
        List<Field> fields = new ArrayList<>();
        while (cls != null && cls != Object.class) {
            fields.addAll(Arrays.asList(cls.getDeclaredFields()));
            cls = cls.getSuperclass();
        }
        return fields;
    }

    private static Object getFieldValue(Object obj, String name) {
        if (obj == null) return null;
        for (Field f : getAllFields(obj.getClass())) {
            if (f.getName().equals(name)) {
                try { f.setAccessible(true); return f.get(obj); }
                catch (Exception ignored) {}
            }
        }
        return null;
    }

    private static String getStringField(Object obj, String name) {
        Object val = getFieldValue(obj, name);
        return val instanceof String s ? s : "";
    }

    public static String exportDefaults(Class<?>... classes) {
        com.google.gson.JsonObject o = new com.google.gson.JsonObject();
        for (Class<?> c : classes) {
            for (Map.Entry<String, ModConfigSpec.ConfigValue<?>> e : buildValueMap(c).entrySet()) {
                if (e.getKey().startsWith("Message Source")) continue;
                if (e.getValue().getDefault() instanceof String s) o.addProperty(e.getKey(), s);
            }
        }
        return new com.google.gson.GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(o);
    }
}