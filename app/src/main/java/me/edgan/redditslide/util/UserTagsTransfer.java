package me.edgan.redditslide.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import me.edgan.redditslide.UserTags;
import me.edgan.redditslide.Visuals.Palette;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * The file "Export user tags" writes and "Import user tags" reads (issue #322): the tag and color
 * put on other users from their profile, and nothing else. A full backup restore replaces every
 * login and setting on the install it lands on, so it cannot carry tags to an install signed in to
 * a different account; this file can.
 *
 * <pre>
 * {
 *   "type" : "slide-user-tags",
 *   "version" : 1,
 *   "users" : {
 *     "alice" : { "tag" : "Game dev", "color" : -16776961 },
 *     "bob" : { "color" : -65536 }
 *   }
 * }
 * </pre>
 *
 * <p>Usernames are lowercased, as they are stored. An import adds to what is already there: for a
 * user in both, the file wins, and users only on this install are left alone.
 */
@NullMarked
public final class UserTagsTransfer {

    private static final String TYPE = "slide-user-tags";
    private static final int VERSION = 1;

    private static final String KEY_TYPE = "type";
    private static final String KEY_VERSION = "version";
    private static final String KEY_USERS = "users";
    private static final String KEY_TAG = "tag";
    private static final String KEY_COLOR = "color";

    /**
     * Tens of thousands of users would still be well under this. The import picker offers every
     * file on the device, so anything bigger was picked by mistake, and reading it whole could
     * exhaust the heap before the parser got to reject it.
     */
    private static final int MAX_BYTES = 4 * 1024 * 1024;

    private static final int COPY_BUFFER = 8192;

    /** Thread-safe once configured; export and import run on a background thread. */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private UserTagsTransfer() {}

    /** One user's tag and color. At least one of the two is set. */
    public static final class Entry {
        public final @Nullable String tag;
        public final @Nullable Integer color;

        public Entry(@Nullable String tag, @Nullable Integer color) {
            this.tag = tag;
            this.color = color;
        }
    }

    /** Every user this install has a tag or color for, by lowercased username, sorted. */
    public static Map<String, Entry> collect() {
        return merge(UserTags.getAllUserTags(), Palette.getAllUserColors());
    }

    /** The Context-free half of {@link #collect()}: one entry per user found in either map. */
    public static Map<String, Entry> merge(Map<String, String> tags, Map<String, Integer> colors) {
        final Map<String, Entry> users = new TreeMap<>();
        for (Map.Entry<String, String> tag : tags.entrySet()) {
            users.put(tag.getKey(), new Entry(tag.getValue(), colors.get(tag.getKey())));
        }
        for (Map.Entry<String, Integer> color : colors.entrySet()) {
            if (!users.containsKey(color.getKey())) {
                users.put(color.getKey(), new Entry(null, color.getValue()));
            }
        }
        return users;
    }

    public static String toJson(Map<String, Entry> users) throws IOException {
        final ObjectNode root = MAPPER.createObjectNode();
        root.put(KEY_TYPE, TYPE);
        root.put(KEY_VERSION, VERSION);
        final ObjectNode usersNode = root.putObject(KEY_USERS);
        for (Map.Entry<String, Entry> user : users.entrySet()) {
            final ObjectNode userNode = usersNode.putObject(user.getKey());
            final Entry entry = user.getValue();
            if (entry.tag != null) {
                userNode.put(KEY_TAG, entry.tag);
            }
            if (entry.color != null) {
                userNode.put(KEY_COLOR, entry.color.intValue());
            }
        }
        return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(root);
    }

    /**
     * Reads what {@link #toJson(Map)} wrote. A user with neither a usable tag nor a usable color is
     * skipped rather than failing the whole file.
     *
     * @return the users in the file, by lowercased username; never empty
     * @throws IOException if the file is not a user tags export this version of Slide can read, or
     *     has no users in it
     */
    public static Map<String, Entry> fromJson(String json) throws IOException {
        final JsonNode root = MAPPER.readTree(json);
        if (root == null
                || !root.isObject()
                || !TYPE.equals(root.path(KEY_TYPE).asText())
                || root.path(KEY_VERSION).asInt(0) != VERSION) {
            throw new IOException("Not a Slide user tags export");
        }

        final Map<String, Entry> users = new TreeMap<>();
        for (Map.Entry<String, JsonNode> user : root.path(KEY_USERS).properties()) {
            final String name = user.getKey().trim().toLowerCase(Locale.ENGLISH);
            final JsonNode tagNode = user.getValue().path(KEY_TAG);
            final JsonNode colorNode = user.getValue().path(KEY_COLOR);

            final String tag =
                    tagNode.isTextual() && !tagNode.asText().trim().isEmpty()
                            ? tagNode.asText()
                            : null;
            final Integer color =
                    colorNode.isIntegralNumber() && colorNode.canConvertToInt()
                            ? colorNode.intValue()
                            : null;
            if (!name.isEmpty() && (tag != null || color != null)) {
                users.put(name, new Entry(tag, color));
            }
        }
        if (users.isEmpty()) {
            throw new IOException("Slide user tags export has no users in it");
        }
        return users;
    }

    /**
     * Drains {@code in} as UTF-8.
     *
     * @throws IOException if it holds more than {@link #MAX_BYTES}
     */
    public static String read(InputStream in) throws IOException {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final byte[] buffer = new byte[COPY_BUFFER];
        int read;
        while ((read = in.read(buffer)) != -1) {
            if (out.size() > MAX_BYTES - read) {
                throw new IOException("User tags file is larger than " + MAX_BYTES + " bytes");
            }
            out.write(buffer, 0, read);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    /** Stores every user in {@code users}, replacing any tag or color already set for them. */
    public static void apply(Map<String, Entry> users) {
        for (Map.Entry<String, Entry> user : users.entrySet()) {
            final Entry entry = user.getValue();
            if (entry.tag != null) {
                UserTags.setUserTag(user.getKey(), entry.tag);
            }
            if (entry.color != null) {
                Palette.setColorUser(user.getKey(), entry.color);
            }
        }
    }
}
