package me.edgan.redditslide.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import me.edgan.redditslide.Reddit;
import me.edgan.redditslide.UserTags;
import me.edgan.redditslide.Visuals.Palette;
import me.edgan.redditslide.util.UserTagsTransfer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * {@link UserTagsTransfer}: "Export user tags" and "Import user tags" (issue #322).
 *
 * <p>What is pinned: an export carries every user tag and user color and nothing else from the
 * files they share; an import adds to what is there, the file winning for a user in both; and a
 * file that is not an export is refused rather than half-applied.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, application = Application.class)
public class UserTagsTransferTest {

    private static final int BLUE = 0xFF0000FF;
    private static final int RED = 0xFFFF0000;
    private static final int GREEN = 0xFF00FF00;

    @Before
    public void setUp() {
        final Context context = ApplicationProvider.getApplicationContext();
        Reddit.tags = context.getSharedPreferences("TAGS", Context.MODE_PRIVATE);
        Reddit.colors = context.getSharedPreferences("COLOR", Context.MODE_PRIVATE);
        // The sandbox is shared with same-config classes, so start from empty files.
        Reddit.tags.edit().clear().commit();
        Reddit.colors.edit().clear().commit();
    }

    @After
    public void tearDown() {
        Reddit.tags.edit().clear().commit();
        Reddit.colors.edit().clear().commit();
        TestUtils.clearRedditTags();
        TestUtils.clearRedditColors();
    }

    // ---------------------------------------------------------------------
    // Export
    // ---------------------------------------------------------------------

    @Test
    public void collectTakesUserTagsAndUserColorsOnly() {
        UserTags.setUserTag("Alice", "Game dev");
        Palette.setColorUser("Alice", BLUE);
        Palette.setColorUser("Bob", RED);
        // Shares the COLOR file with user colors, but is a subreddit's.
        Palette.setColor("Android", GREEN);
        // Set from the profile dialog with the field left blank: no label to carry over.
        UserTags.setUserTag("Carol", "");

        final Map<String, UserTagsTransfer.Entry> users = UserTagsTransfer.collect();

        assertEquals(Arrays.asList("alice", "bob"), new ArrayList<>(users.keySet()));
        assertEquals("Game dev", entry(users, "alice").tag);
        assertEquals(Integer.valueOf(BLUE), entry(users, "alice").color);
        assertNull(entry(users, "bob").tag);
        assertEquals(Integer.valueOf(RED), entry(users, "bob").color);
    }

    @Test
    public void nothingTaggedCollectsNothing() {
        Palette.setColor("Android", GREEN);
        assertTrue(UserTagsTransfer.collect().isEmpty());
    }

    @Test
    public void exportRoundTrips() throws IOException {
        UserTags.setUserTag("Alice", "Game dev");
        Palette.setColorUser("Alice", BLUE);
        Palette.setColorUser("Bob", RED);
        UserTags.setUserTag("Dave", "Expert: \"woodworking\" — ünïcödé");

        final Map<String, UserTagsTransfer.Entry> exported = UserTagsTransfer.collect();
        final Map<String, UserTagsTransfer.Entry> read =
                UserTagsTransfer.fromJson(UserTagsTransfer.toJson(exported));

        assertEquals(exported.keySet(), read.keySet());
        for (String user : exported.keySet()) {
            assertEquals(entry(exported, user).tag, entry(read, user).tag);
            assertEquals(entry(exported, user).color, entry(read, user).color);
        }
    }

    // ---------------------------------------------------------------------
    // Import
    // ---------------------------------------------------------------------

    @Test
    public void importOnAnotherInstallAppliesEverything() throws IOException {
        UserTags.setUserTag("Alice", "Game dev");
        Palette.setColorUser("Alice", BLUE);
        Palette.setColorUser("Bob", RED);
        final String file = UserTagsTransfer.toJson(UserTagsTransfer.collect());

        // The install the file is taken to.
        Reddit.tags.edit().clear().commit();
        Reddit.colors.edit().clear().commit();
        UserTagsTransfer.apply(UserTagsTransfer.fromJson(file));

        assertEquals("Game dev", UserTags.getUserTag("alice"));
        assertEquals(BLUE, Palette.getColorUser("alice"));
        assertEquals(RED, Palette.getColorUser("bob"));
        assertFalse(UserTags.isUserTagged("bob"));
    }

    @Test
    public void importReplacesWhatTheFileHasAndKeepsTheRest() throws IOException {
        UserTags.setUserTag("alice", "Old tag");
        Palette.setColorUser("alice", RED);
        UserTags.setUserTag("dave", "Only here");
        Palette.setColorUser("dave", GREEN);

        final Map<String, UserTagsTransfer.Entry> file = new TreeMap<>();
        file.put("alice", new UserTagsTransfer.Entry("New tag", BLUE));
        file.put("erin", new UserTagsTransfer.Entry("Newcomer", null));
        UserTagsTransfer.apply(UserTagsTransfer.fromJson(UserTagsTransfer.toJson(file)));

        assertEquals("New tag", UserTags.getUserTag("alice"));
        assertEquals(BLUE, Palette.getColorUser("alice"));
        assertEquals("Only here", UserTags.getUserTag("dave"));
        assertEquals(GREEN, Palette.getColorUser("dave"));
        assertEquals("Newcomer", UserTags.getUserTag("erin"));
        assertFalse(Reddit.colors.contains("USERerin"));
    }

    @Test
    public void aUserWithOnlyAColorKeepsTheirTag() throws IOException {
        // The file has nothing to say about Alice's tag, so it is not a removal.
        UserTags.setUserTag("alice", "Game dev");
        UserTagsTransfer.apply(
                UserTagsTransfer.fromJson(
                        file("\"alice\": {\"color\": " + BLUE + "}")));

        assertEquals("Game dev", UserTags.getUserTag("alice"));
        assertEquals(BLUE, Palette.getColorUser("alice"));
    }

    @Test
    public void importedUsernamesAreLowercased() throws IOException {
        final Map<String, UserTagsTransfer.Entry> users =
                UserTagsTransfer.fromJson(file("\" Alice \": {\"tag\": \"Game dev\"}"));
        assertEquals(Collections.singleton("alice"), users.keySet());

        UserTagsTransfer.apply(users);
        assertEquals("Game dev", UserTags.getUserTag("ALICE"));
    }

    @Test
    public void unusableEntriesAreSkippedNotFatal() throws IOException {
        final Map<String, UserTagsTransfer.Entry> users =
                UserTagsTransfer.fromJson(
                        file(
                                "\"blank\": {\"tag\": \"   \"},"
                                        + "\"stringcolor\": {\"tag\": \"Kept\", \"color\": \"red\"},"
                                        + "\"hugecolor\": {\"color\": 99999999999},"
                                        + "\"notobject\": \"Game dev\","
                                        + "\"\": {\"tag\": \"No name\"},"
                                        + "\"ok\": {\"tag\": \"Fine\", \"color\": "
                                        + RED
                                        + "}"));

        assertEquals(Arrays.asList("ok", "stringcolor"), new ArrayList<>(users.keySet()));
        assertEquals("Kept", entry(users, "stringcolor").tag);
        assertNull(entry(users, "stringcolor").color);
        assertEquals(Integer.valueOf(RED), entry(users, "ok").color);
    }

    @Test
    public void filesThatAreNotAnExportAreRefused() {
        for (String json :
                Arrays.asList(
                        "",
                        "not json",
                        "[]",
                        "{}",
                        // A Megareddit export, the other JSON file Slide writes.
                        "[{\"name\": \"CuteAnimals\", \"tags\": [\"cat\"]}]",
                        "{\"type\": \"something-else\", \"version\": 1, \"users\": {}}",
                        "{\"type\": \"slide-user-tags\", \"version\": 2, \"users\":"
                                + " {\"alice\": {\"tag\": \"x\"}}}",
                        "{\"type\": \"slide-user-tags\", \"users\": {\"alice\": {\"tag\": \"x\"}}}",
                        file(""),
                        file("\"alice\": {}"))) {
            assertThrows(json, IOException.class, () -> UserTagsTransfer.fromJson(json));
        }
    }

    // ---------------------------------------------------------------------
    // Reading the picked file
    // ---------------------------------------------------------------------

    @Test
    public void readDecodesUtf8() throws IOException {
        final String json = file("\"alice\": {\"tag\": \"ünïcödé — 😀\"}");
        assertEquals(
                json,
                UserTagsTransfer.read(
                        new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    public void readRefusesAFilePickedByMistake() {
        // A video tapped in the picker: refused at the cap instead of read whole.
        final byte[] huge = new byte[4 * 1024 * 1024 + 1];
        assertThrows(
                IOException.class,
                () -> UserTagsTransfer.read(new ByteArrayInputStream(huge)));
    }

    @Test
    public void readAcceptsAFileExactlyAtTheCap() throws IOException {
        final byte[] atCap = new byte[4 * 1024 * 1024];
        Arrays.fill(atCap, (byte) ' ');
        assertEquals(atCap.length, UserTagsTransfer.read(new ByteArrayInputStream(atCap)).length());
    }

    private static UserTagsTransfer.Entry entry(
            Map<String, UserTagsTransfer.Entry> users, String name) {
        final UserTagsTransfer.Entry entry = users.get(name);
        assertNotNull(entry);
        return entry;
    }

    /** An export with {@code users} as its users object's body. */
    private static String file(String users) {
        return "{\"type\": \"slide-user-tags\", \"version\": 1, \"users\": {" + users + "}}";
    }
}
