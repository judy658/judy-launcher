import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class JudycraftLauncher {
    private static final Color ACCENT = new Color(88, 190, 108);
    private static final Color ERROR = new Color(240, 104, 104);
    private static final Color TEXT_DIM = new Color(178, 186, 200);
    private static final int[] RAM_OPTIONS = {2048, 3072, 4096, 6144, 8192, 12288, 16384};
    private static final String FABRIC_PROFILE_URL = "https://meta.fabricmc.net/v2/versions/loader/26.1/0.20.1/profile/json";
    private static final String MODRINTH_API = "https://api.modrinth.com/v2";
    private static final String FABRIC_API_PROJECT_ID = "P7dR8mSH";
    private static final String LAUNCHER_VERSION = "1.4.6";
    private static final String SPEAKER_MOD_FILE = "judyspeakers-fabric-1.0.0.jar";
    private static final String SPEAKER_MOD_RESOURCE = "/judyspeakers-mod.jar";
    private static final String UPDATE_INFO_URL = "https://raw.githubusercontent.com/judy658/judy-launcher/main/surum.properties";

    private static Path appRoot;
    private static Path root;
    private static Path gameDataRoot;
    private static Path runDir;
    private static Path librariesDir;
    private static Path assetsDir;
    private static Path logFile;
    private static Path propsFile;
    private static Path profilesFile;
    private static final Properties props = new Properties();
    private static final Properties profileProps = new Properties();
    private static final LinkedHashMap<String, Profile> profiles = new LinkedHashMap<>();
    private static final List<String> profileOrder = new ArrayList<>();
    private static String activeProfileId = "default";
    private static boolean suppressFabricEvent = false;
    private static int ramMb = 4096;
    private static String currentUsername = "Player";
    private static boolean slimModel = false;
    private static BufferedImage currentSkin;
    private static boolean gameRunning = false;
    private static boolean fabricEnabled = true;
    private static List<ModEntry> modEntries = new ArrayList<>();

    private static JFrame frame;
    private static LauncherPanel launcherPanel;
    private static FlatButton ramButton;
    private static ToggleButton resolutionToggle;
    private static DarkTextField widthField;
    private static DarkTextField heightField;
    private static FlatButton launchButton;
    private static DarkTextField nameField;
    private static JLabel nameHint;
    private static JLabel skinStatusLabel;
    private static JLabel summaryNameLabel;
    private static JLabel summarySkinLabel;
    private static HeadPanel summaryHead;
    private static FlatButton modelButton;
    private static PlayerPreviewPanel previewPanel;
    private static ToggleButton fabricToggle;
    private static JLabel modsInfoLabel;
    private static ModListPanel modListPanel;
    private static FlatButton profileButton;
    private static JLabel statusLabel;
    private static CardLayout contentLayout;
    private static JPanel contentPanel;
    private static NavTab navPlay;
    private static NavTab navProfile;
    private static NavTab navMods;
    private static NavTab navProfiles;
    private static NavTab navSettings;
    private static String activeTab = "play";
    private static JLabel playProfileNameLabel;
    private static JLabel playProfileMetaLabel;
    private static JLabel playPlayerNameLabel;
    private static JLabel playPlayerSkinLabel;
    private static PlayerPreviewPanel playPreviewPanel;
    private static JLabel editorNameLabel;
    private static ProfileListPanel profileListPanel;
    private static final String SPECIAL_SERVER_ID = "judycraft";
    private static final String DEFAULT_SERVER_NAME = "judycraft";
    private static final String DEFAULT_SERVER_ADDRESS = "play.judy.com.tr:25565";
    private static String specialServerName = DEFAULT_SERVER_NAME;
    private static String specialServerAddress = DEFAULT_SERVER_ADDRESS;
    private static boolean specialServerResourcePack = true;
    private static String specialServerInfoSource = "yerel dosya";
    private static final String DEFAULT_SERVER_INFO_URL = "https://judy.com.tr/api/server-info";
    private static String serverInfoUrl = DEFAULT_SERVER_INFO_URL;
    private static boolean specialServerVisible = true;
    private static boolean specialServerModded = false;
    private static final String DEFAULT_SERVER_DESCRIPTION = "Minecraft 26.1 • Sesli sohbetli özel sunucu";
    private static String specialServerDescription = DEFAULT_SERVER_DESCRIPTION;
    private static Font pixelFont;
    private static BufferedImage buttonNormal;
    private static BufferedImage buttonHighlighted;
    private static BufferedImage buttonDisabled;
    private static BufferedImage checkboxNormal;
    private static BufferedImage checkboxHighlighted;
    private static BufferedImage checkboxSelected;
    private static BufferedImage checkboxSelectedHighlighted;
    private static Clip clickClip;
    private static boolean clickLoaded = false;
    private static boolean updateAvailable = false;
    private static String updateJarUrl = "";
    private static String updateVersion = "";
    private static boolean updateChecking = false;
    private static JLabel updateStatusLabel;
    private static FlatButton updateNowButton;
    private static FlatButton updateCheckButton;
    private static JLabel playRamSummary;
    private static JLabel playResSummary;
    private static JLabel playFabricSummary;
    private static final LinkedHashMap<String, String> specialServerMods = new LinkedHashMap<>();
    private static JLabel serverNameLabel;
    private static JLabel serverAddressLabel;
    private static JLabel serverDescriptionLabel;
    private static BufferedImage serverCover;
    private static JLabel serverBadgeLabel;
    private static JLabel serverDotLabel;
    private static JLabel serverStatusLabel;
    private static Timer serverStatusTimer;
    private static boolean serverStatusLoading = false;
    private static NavTab navServers;
    private static ToggleButton specialServerToggle;
    private static JLabel specialServerStateLabel;
    private static JLabel specialServerRequirementLabel;
    private static NavTab navSkin;
    private static SkinStoreGrid skinStoreGrid;
    private static JScrollPane skinStoreScroll;
    private static JLabel skinStoreStatus;
    private static FlatButton skinMoreButton;
    private static FlatButton skinRefreshButton;
    private static List<StoreSkin> storeSkins = new ArrayList<>();
    private static String storeNextCursor = "";
    private static String storeQuery = "";
    private static boolean storeLoading = false;
    private static boolean storeLoadingAppend = false;
    private static boolean storeLoadedOnce = false;
    private static DarkTextField skinSearchField;
    private static FlatButton skinClearButton;
    private static final Map<String, BufferedImage> STORE_SKIN_IMAGES = new ConcurrentHashMap<>();
    private static final Set<String> STORE_SKIN_IMAGE_FAILED = ConcurrentHashMap.newKeySet();
    private static final Set<String> STORE_SKIN_IMAGE_PENDING = ConcurrentHashMap.newKeySet();
    private static final ExecutorService SKIN_IMAGE_POOL = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "Judycraft-SkinImages");
        t.setDaemon(true);
        return t;
    });
    private static List<LibrarySkin> librarySkins = new ArrayList<>();
    private static boolean libraryLoaded = false;
    private static final String MINESKIN_API = "https://api.mineskin.org/v2";
    private static final String MINESKIN_TEXTURE_URL = "https://textures.minecraft.net/texture/";
    private static final String ACTIVE_LIBRARY_SKIN_KEY = "activeLibrarySkin";

    public static void main(String[] args) throws Exception {
        appRoot = findRoot();
        root = resolveDataRoot(appRoot);
        gameDataRoot = findGameDataRoot(appRoot);
        try {
            Files.createDirectories(root);
        } catch (IOException ignored) {
        }
        runDir = root.resolve("run");
        librariesDir = gameDataRoot.resolve("libraries");
        assetsDir = gameDataRoot.resolve("assets");
        propsFile = root.resolve("launcher.properties");
        logFile = runDir.resolve("logs").resolve("launcher-game.log");
        loadUiAssets();
        loadProps();
        loadProfiles();
        loadSpecialServerInfo();
        syncSpecialServerToProfiles();
        fabricEnabled = activeProfile().fabric;
        currentUsername = readUsername();
        slimModel = "SLIM".equalsIgnoreCase(readModel());
        if (args.length > 0 && args[0].equals("--launch-now")) {
            Process process = startGame();
            System.out.println("Game process started, log: " + logFile);
            System.exit(process.waitFor());
        }
        if (args.length > 0 && args[0].equals("--preview-login")) {
            SwingUtilities.invokeAndWait(() -> showLoginOverlay("", currentUsername));
            Thread.sleep(4000);
            SwingUtilities.invokeAndWait(JudycraftLauncher::hideLoginOverlay);
            System.exit(0);
        }
        SwingUtilities.invokeLater(JudycraftLauncher::buildUi);
    }

    private static Path resolveDataRoot(Path base) {
        if (Files.isRegularFile(base.resolve("app").resolve("JudycraftLauncher.jar"))) {
            String local = System.getenv("LOCALAPPDATA");
            Path parent = (local == null || local.isBlank())
                ? Paths.get(System.getProperty("user.home"), "AppData", "Local")
                : Paths.get(local);
            return parent.resolve("Judycraft");
        }
        return base;
    }

    private static Path findGameDataRoot(Path base) {
        Path bundled = base.resolve("app").resolve("game");
        if (Files.isDirectory(bundled)) {
            return bundled;
        }
        return base;
    }

    private static Path findRoot() {
        try {
            URI location = JudycraftLauncher.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            Path path = Paths.get(location).toAbsolutePath();
            if (Files.isRegularFile(path)) {
                path = path.getParent();
            }
            String dirName = path.getFileName() == null ? "" : path.getFileName().toString();
            if (dirName.equals("launcher")) {
                return path.getParent();
            }
            if (dirName.equals("app")) {
                Path base = path.getParent();
                if (base != null && (Files.isDirectory(base.resolve("runtime"))
                        || Files.exists(base.resolve("JudycraftLauncher.exe")))) {
                    return base;
                }
            }
            return path;
        } catch (Exception e) {
            return Paths.get("").toAbsolutePath();
        }
    }

    private static Font uiFont(int style, int size) {
        if (pixelFont != null) {
            return pixelFont.deriveFont(style, (float) size);
        }
        String[] preferred = {"Segoe UI", "Arial"};
        List<String> available = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String name : preferred) {
            if (available.contains(name)) {
                return new Font(name, style, size);
            }
        }
        return new Font(Font.SANS_SERIF, style, size);
    }

    private static Font displayFont(int style, int size) {
        if (pixelFont != null) {
            return pixelFont.deriveFont(style, (float) size);
        }
        String[] preferred = {"Bahnschrift", "Segoe UI Black", "Segoe UI", "Arial"};
        List<String> available = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String name : preferred) {
            if (available.contains(name)) {
                return new Font(name, style, size);
            }
        }
        return new Font(Font.SANS_SERIF, style, size);
    }

    private static InputStream resourceStream(String path) {
        return JudycraftLauncher.class.getResourceAsStream(path);
    }

    private static BufferedImage loadResourceImage(String path) {
        try (InputStream in = resourceStream(path)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private static void loadUiAssets() {
        buttonNormal = loadResourceImage("/button/button.png");
        buttonHighlighted = loadResourceImage("/button/button_highlighted.png");
        buttonDisabled = loadResourceImage("/button/button_disabled.png");
        serverCover = loadResourceImage("/server/cover.jpg");
        checkboxNormal = loadResourceImage("/button/checkbox.png");
        checkboxHighlighted = loadResourceImage("/button/checkbox_highlighted.png");
        checkboxSelected = loadResourceImage("/button/checkbox_selected.png");
        checkboxSelectedHighlighted = loadResourceImage("/button/checkbox_selected_highlighted.png");
        try (InputStream in = resourceStream("/font/minecraft.ttf")) {
            if (in != null) {
                pixelFont = Font.createFont(Font.TRUETYPE_FONT, in);
            }
        } catch (Exception ignored) {
        }
    }

    private static void playClickSound() {
        try {
            if (!clickLoaded) {
                clickLoaded = true;
                try (InputStream in = resourceStream("/ses/click.wav")) {
                    if (in != null) {
                        AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(in));
                        Clip clip = AudioSystem.getClip();
                        clip.open(audio);
                        clickClip = clip;
                    }
                }
            }
            if (clickClip != null) {
                clickClip.stop();
                clickClip.setFramePosition(0);
                clickClip.start();
            }
        } catch (Exception ignored) {
        }
    }

    private static void drawNineSlice(Graphics2D g2, BufferedImage img, int x, int y, int w, int h, int border, int scale) {
        if (img == null || w <= 0 || h <= 0) {
            return;
        }
        int sw = img.getWidth();
        int sh = img.getHeight();
        int b = border;
        int db = b * scale;
        if (w < db * 2) {
            scale = 1;
            db = b;
        }
        if (w < db * 2 || h < db * 2) {
            g2.drawImage(img, x, y, w, h, null);
            return;
        }
        int[] sx = {0, b, sw - b, sw};
        int[] dx = {x, x + db, x + w - db, x + w};
        int[] sy = {0, b, sh - b, sh};
        int[] dy = {y, y + db, y + h - db, y + h};
        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int dx0 = dx[col];
                int dy0 = dy[row];
                int dw = dx[col + 1] - dx0;
                int dh = dy[row + 1] - dy0;
                int sx0 = sx[col];
                int sy0 = sy[row];
                int sWid = sx[col + 1] - sx0;
                int sHei = sy[row + 1] - sy0;
                if (dw > 0 && dh > 0 && sWid > 0 && sHei > 0) {
                    g2.drawImage(img, dx0, dy0, dx0 + dw, dy0 + dh, sx0, sy0, sx0 + sWid, sy0 + sHei, null);
                }
            }
        }
        if (oldInterp != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
        }
    }

    private static void drawCenteredText(Graphics2D g2, String text, int w, int h, int yOffset, Color color, boolean shadow) {
        g2.setFont(g2.getFont());
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(text)) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent() + yOffset;
        if (shadow) {
            g2.setColor(new Color(0, 0, 0, 150));
            g2.drawString(text, tx + 1, ty + 1);
        }
        g2.setColor(color);
        g2.drawString(text, tx, ty);
    }

    private static void loadProps() {
        try {
            if (Files.isRegularFile(propsFile)) {
                try (java.io.Reader reader = Files.newBufferedReader(propsFile, StandardCharsets.UTF_8)) {
                    props.load(reader);
                }
            }
        } catch (IOException ignored) {
        }
        int ram;
        try {
            ram = Integer.parseInt(props.getProperty("ramMb", "4096").trim());
        } catch (NumberFormatException e) {
            ram = 4096;
        }
        ramMb = nearestRamOption(Math.max(1024, Math.min(32768, ram)));
        fabricEnabled = !"false".equalsIgnoreCase(props.getProperty("fabricEnabled", "true"));
        specialServerVisible = !"false".equalsIgnoreCase(props.getProperty("specialServerVisible", "true"));
        serverInfoUrl = props.getProperty("serverInfoUrl", "").trim();
        if (serverInfoUrl.isEmpty()
                || serverInfoUrl.contains("KULLANICI")
                || serverInfoUrl.equals("http://185.246.113.196:8080/api/server-info")
                || serverInfoUrl.equals("https://raw.githubusercontent.com/judy658/judy-launcher/main/sunucu-bilgileri.properties")) {
            serverInfoUrl = DEFAULT_SERVER_INFO_URL;
        }
    }

    private static class Profile {
        final String id;
        String name;
        final String dir;
        boolean fabric;

        Profile(String id, String name, String dir, boolean fabric) {
            this.id = id;
            this.name = name;
            this.dir = dir;
            this.fabric = fabric;
        }
    }

    private static void loadProfiles() {
        profilesFile = root.resolve("profiles.properties");
        profiles.clear();
        profileOrder.clear();
        profileProps.clear();
        try {
            if (Files.isRegularFile(profilesFile)) {
                try (java.io.Reader reader = Files.newBufferedReader(profilesFile, StandardCharsets.UTF_8)) {
                    profileProps.load(reader);
                }
            }
        } catch (IOException ignored) {
        }
        String order = profileProps.getProperty("order", "");
        for (String raw : order.split(",")) {
            String id = raw.trim();
            if (id.isEmpty() || profiles.containsKey(id)) {
                continue;
            }
            String name = profileProps.getProperty("profile." + id + ".name", id);
            String dir = profileProps.getProperty("profile." + id + ".dir", "profiles/" + id);
            boolean fabric = !"false".equalsIgnoreCase(profileProps.getProperty("profile." + id + ".fabric", "true"));
            profiles.put(id, new Profile(id, name, dir, fabric));
            profileOrder.add(id);
        }
        if (!profiles.containsKey("default")) {
            boolean legacyFabric = !"false".equalsIgnoreCase(props.getProperty("fabricEnabled", "true"));
            profiles.put("default", new Profile("default", "Ana Profil", "run", legacyFabric));
            profileOrder.add(0, "default");
        }
        for (String id : profiles.keySet()) {
            if (!profileOrder.contains(id)) {
                profileOrder.add(id);
            }
        }
        String active = profileProps.getProperty("active", "default");
        activeProfileId = profiles.containsKey(active) ? active : profileOrder.get(0);
    }

    private static void saveProfiles() {
        if (profilesFile == null) {
            profilesFile = root.resolve("profiles.properties");
        }
        Properties out = new Properties();
        out.setProperty("order", String.join(",", profileOrder));
        out.setProperty("active", activeProfileId);
        for (Profile p : profiles.values()) {
            out.setProperty("profile." + p.id + ".name", p.name);
            out.setProperty("profile." + p.id + ".dir", p.dir);
            out.setProperty("profile." + p.id + ".fabric", String.valueOf(p.fabric));
        }
        try (java.io.Writer writer = Files.newBufferedWriter(profilesFile, StandardCharsets.UTF_8)) {
            out.store(writer, "Judycraft Profiller");
        } catch (IOException ignored) {
        }
    }

    private static Profile activeProfile() {
        Profile p = profiles.get(activeProfileId);
        if (p == null && !profiles.isEmpty()) {
            p = profiles.values().iterator().next();
            activeProfileId = p.id;
        }
        return p;
    }

    private static Path activeGameDir() {
        Profile p = activeProfile();
        return (p == null ? runDir : root.resolve(p.dir.replace('/', File.separatorChar))).toAbsolutePath().normalize();
    }

    private static Path activeModsDir() {
        return activeGameDir().resolve("mods");
    }

    private static String nextProfileId() {
        long base = System.currentTimeMillis();
        String id = "p" + base;
        int n = 2;
        while (profiles.containsKey(id)) {
            id = "p" + base + "-" + n;
            n++;
        }
        return id;
    }

    private static boolean profileNameExists(String name) {
        for (Profile p : profiles.values()) {
            if (p.name.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    private static String uniqueProfileName(String base) {
        String name = base == null ? "" : base.trim();
        if (name.isEmpty()) {
            name = "Yeni Profil";
        }
        if (name.length() > 40) {
            name = name.substring(0, 40).trim();
        }
        String candidate = name;
        int n = 2;
        while (profileNameExists(candidate)) {
            candidate = name + " (" + n + ")";
            n++;
        }
        return candidate;
    }

    private static Path serverInfoCacheFile() {
        return root.resolve("server").resolve("judycraft-server-info.properties");
    }

    private static Properties readPropertiesQuietly(Path file) {
        Properties p = new Properties();
        try {
            if (file != null && Files.isRegularFile(file)) {
                try (java.io.Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    p.load(reader);
                }
            }
        } catch (IOException ignored) {
        }
        return p;
    }

    private static String cleanServerValue(String value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String v = value.trim();
        if (v.isEmpty() || v.indexOf('\t') >= 0 || v.indexOf('\n') >= 0 || v.indexOf('\r') >= 0) {
            return fallback;
        }
        return v;
    }

    private static void applySpecialServerInfo(Properties req, String source) {
        specialServerMods.clear();
        specialServerName = cleanServerValue(req.getProperty("name"), DEFAULT_SERVER_NAME);
        specialServerAddress = cleanServerValue(req.getProperty("address"), DEFAULT_SERVER_ADDRESS);
        specialServerDescription = cleanServerValue(req.getProperty("description"), DEFAULT_SERVER_DESCRIPTION);
        specialServerResourcePack = !"false".equalsIgnoreCase(req.getProperty("resourcepack", "true").trim());
        specialServerModded = !"false".equalsIgnoreCase(req.getProperty("modded", "false").trim());
        specialServerInfoSource = source;
        for (String raw : req.getProperty("mods", "").split(",")) {
            String token = raw.trim();
            if (token.isEmpty() || token.startsWith("#")) {
                continue;
            }
            String[] parts = token.split(":", 2);
            String projectId = parts[0].trim();
            String modId = parts.length > 1 ? parts[1].trim() : "";
            if (!projectId.isEmpty() && projectId.matches("[A-Za-z0-9_.-]+")) {
                specialServerMods.putIfAbsent(projectId, modId);
            }
        }
    }

    private static void loadSpecialServerInfo() {
        Path legacy = root.resolve("server").resolve("judycraft-requirements.properties");
        Path cache = serverInfoCacheFile();
        if (Files.isRegularFile(cache)) {
            applySpecialServerInfo(readPropertiesQuietly(cache), "önbellek");
        } else {
            applySpecialServerInfo(readPropertiesQuietly(legacy), "yerel dosya");
        }
        if (serverInfoUrl.isEmpty() || serverInfoUrl.contains("KULLANICI")) {
            return;
        }
        try {
            HttpURLConnection connection = openConnection(serverInfoUrl, 3500, 3500);
            connection.setRequestProperty("Accept", "text/plain, */*");
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IOException("HTTP " + code);
            }
            String text;
            try (InputStream in = connection.getInputStream()) {
                text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            Properties remote = new Properties();
            try (java.io.StringReader reader = new java.io.StringReader(text)) {
                remote.load(reader);
            }
            if (cleanServerValue(remote.getProperty("address"), "").isEmpty()) {
                throw new IOException("adres eksik");
            }
            applySpecialServerInfo(remote, serverInfoUrl.contains("githubusercontent") ? "GitHub" : "API");
            try {
                Files.createDirectories(cache.getParent());
                try (java.io.Writer writer = Files.newBufferedWriter(cache, StandardCharsets.UTF_8)) {
                    remote.store(writer, "Judycraft uzak sunucu bilgisi onbellegi");
                }
            } catch (IOException ignored) {
            }
        } catch (Exception ignored) {
            // Uzak dosyaya ulasilamazsa onbellek veya yerel dosya kullanilir.
        }
    }

    private static String requiredModDisplayName(String projectId, String modId) {
        if ("voicechat".equalsIgnoreCase(modId) || "9eGKb6K1".equalsIgnoreCase(projectId)) {
            return "Simple Voice Chat";
        }
        return modId.isEmpty() ? projectId : modId;
    }

    private static List<String> missingSpecialServerModNames() {
        List<String> missing = new ArrayList<>();
        if (!specialServerModded || specialServerMods.isEmpty()) {
            return missing;
        }
        Set<String> enabledModIds = installedModIds();
        for (Map.Entry<String, String> req : specialServerMods.entrySet()) {
            String projectId = req.getKey();
            String modId = req.getValue();
            if (!modId.isEmpty() && !enabledModIds.contains(modId)) {
                missing.add(requiredModDisplayName(projectId, modId));
            }
        }
        return missing;
    }

    private static boolean hasRequiredServerMods(Path modsDir) {
        if (!specialServerModded || specialServerMods.isEmpty()) {
            return true;
        }
        Set<String> ids = new HashSet<>();
        if (modsDir != null && Files.isDirectory(modsDir)) {
            try (Stream<Path> stream = Files.list(modsDir)) {
                List<Path> jars = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                    .toList();
                for (Path jar : jars) {
                    collectModIds(jar, ids, 0);
                }
            } catch (IOException ignored) {
            }
        }
        for (Map.Entry<String, String> req : specialServerMods.entrySet()) {
            String modId = req.getValue();
            if (!modId.isEmpty() && !ids.contains(modId)) {
                return false;
            }
        }
        return true;
    }

    private static String specialServerRequirementText() {
        String modPart = specialServerModded
            ? "Modlu sunucu: Fabric ile başlatılır. Gereken modlar (" + specialServerMods.size() + ") eksikse indirme izni sorulur; izin verilmezse sunucuya girilmez."
            : "Normal sunucu: Fabric ve ek mod gerekmez.";
        List<String> missingMods = specialServerModded ? missingSpecialServerModNames() : List.of();
        if (!missingMods.isEmpty()) {
            modPart += " Eksik: " + String.join(", ", missingMods) + ".";
        }
        String packPart = specialServerResourcePack ? "Kaynak paketi: her zaman açık." : "Kaynak paketi: oyun sorar.";
        return modPart + " " + packPart + " Bilgi kaynağı: " + specialServerInfoSource + ".";
    }

    private static String specialServerText(boolean include) {
        return include ? specialServerName + "\t" + specialServerAddress + "\t" + (specialServerResourcePack ? "true" : "false") + "\n" : "";
    }

    private static void syncSpecialServerToDir(Path dir, boolean include) {
        if (dir == null) {
            return;
        }
        try {
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("judycraft-servers.txt"), specialServerText(include), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    private static void syncSpecialServerToProfiles() {
        for (String id : profileOrder) {
            Profile p = profiles.get(id);
            if (p != null) {
                Path dir = root.resolve(p.dir).toAbsolutePath().normalize();
                boolean include = specialServerVisible && (!specialServerModded || p.fabric)
                    && (!specialServerModded || hasRequiredServerMods(dir.resolve("mods")));
                syncSpecialServerToDir(dir, include);
            }
        }
        boolean runFabric = fabricEnabled;
        Profile def = profiles.get("default");
        if (def != null) {
            runFabric = def.fabric;
        }
        boolean runInclude = specialServerVisible && (!specialServerModded
            || (runFabric && hasRequiredServerMods(runDir.resolve("mods"))));
        syncSpecialServerToDir(runDir, runInclude);
    }

    private static void updateSpecialServerLabels() {
        if (serverNameLabel != null) {
            serverNameLabel.setText(specialServerName);
        }
        if (serverAddressLabel != null) {
            serverAddressLabel.setText(specialServerAddress);
        }
        if (serverDescriptionLabel != null) {
            serverDescriptionLabel.setText(specialServerDescription);
        }
        if (serverBadgeLabel != null) {
            serverBadgeLabel.setText(specialServerResourcePack ? "KAYNAK PAKETİ: HER ZAMAN AÇIK" : "KAYNAK PAKETİ: OYUN SORAR");
        }
    }

    private static void updateSpecialServerStateLabel() {
        if (specialServerStateLabel != null) {
            if (!specialServerVisible) {
                specialServerStateLabel.setText("Şu an: Gizli");
                specialServerStateLabel.setForeground(TEXT_DIM);
            } else {
                Profile p = activeProfile();
                boolean fab = p != null ? p.fabric : fabricEnabled;
                if (specialServerModded && !fab) {
                    specialServerStateLabel.setText("Fabric kapalı: görünmez");
                    specialServerStateLabel.setForeground(ERROR);
                } else if (specialServerModded && !hasRequiredServerMods(activeGameDir().resolve("mods"))) {
                    specialServerStateLabel.setText("Eksik zorunlu mod: listede görünmez");
                    specialServerStateLabel.setForeground(ERROR);
                } else {
                    specialServerStateLabel.setText("Şu an: Görünür" + (specialServerModded ? " (Fabric)" : ""));
                    specialServerStateLabel.setForeground(ACCENT);
                }
            }
        }
        if (specialServerRequirementLabel != null) {
            specialServerRequirementLabel.setText("<html>" + specialServerRequirementText() + "</html>");
        }
    }

    private static void setSpecialServerVisible(boolean visible) {
        specialServerVisible = visible;
        if (visible && specialServerModded) {
            Profile p = activeProfile();
            if (p != null && !p.fabric) {
                fabricEnabled = true;
                p.fabric = true;
                saveProfiles();
                suppressFabricEvent = true;
                if (fabricToggle != null) {
                    fabricToggle.setSelected(true);
                }
                suppressFabricEvent = false;
                updateModsInfo();
                refreshPlayTab();
            }
        }
        saveProps();
        syncSpecialServerToProfiles();
        updateSpecialServerStateLabel();
        if (statusLabel != null) {
            statusLabel.setText(visible
                ? specialServerName + " oyun içi sunucu listesinde gösteriliyor"
                : specialServerName + " oyun içi sunucu listesinde gizlendi");
        }
    }

    private static void prepareSpecialServerForLaunch() {
        if (!specialServerVisible || !specialServerModded) {
            syncSpecialServerToProfiles();
            updateSpecialServerStateLabel();
            return;
        }
        Profile p = activeProfile();
        if (p != null && !p.fabric) {
            fabricEnabled = true;
            p.fabric = true;
            saveProfiles();
            suppressFabricEvent = true;
            if (fabricToggle != null) {
                fabricToggle.setSelected(true);
            }
            suppressFabricEvent = false;
            updateModsInfo();
            refreshPlayTab();
        }
        saveProps();
        syncSpecialServerToProfiles();
        updateSpecialServerStateLabel();
    }

    private static int downloadSpecialServerRequirements(Consumer<String> progress) throws IOException {
        if (specialServerMods.isEmpty()) {
            return 0;
        }
        progress.accept("Sunucu gereksinimleri kontrol ediliyor...");
        Set<String> enabledModIds = installedModIds();
        Map<String, Path> projectFiles = null;
        Map<String, Path> allProjectFiles = null;
        Set<String> projects = null;
        int installed = 0;
        for (Map.Entry<String, String> req : specialServerMods.entrySet()) {
            String projectId = req.getKey();
            String modId = req.getValue();
            if (!modId.isEmpty() && enabledModIds.contains(modId)) {
                continue;
            }
            if (projectFiles == null) {
                projectFiles = installedProjectFiles();
                allProjectFiles = installedProjectFiles(true);
                projects = new HashSet<>(projectFiles.keySet());
            }
            if (projects.contains(projectId)) {
                continue;
            }
            Path disabled = allProjectFiles.get(projectId);
            if (disabled != null) {
                String fileName = disabled.getFileName().toString();
                if (fileName.toLowerCase(Locale.ROOT).endsWith(".disabled")) {
                    String enabledName = fileName.substring(0, fileName.length() - ".disabled".length());
                    Path enabled = disabled.resolveSibling(enabledName);
                    Files.move(disabled, enabled, StandardCopyOption.REPLACE_EXISTING);
                    projectFiles.put(projectId, enabled);
                    projects.add(projectId);
                    if (!modId.isEmpty()) {
                        enabledModIds.add(modId);
                    }
                    progress.accept("Gereken mod etkinleştirildi: " + enabledName);
                    continue;
                }
            }
            installed += installProject(projectId, projects, projectFiles, 0, progress);
            if (!modId.isEmpty()) {
                enabledModIds.add(modId);
            }
        }
        Set<String> finalIds = installedModIds();
        for (Map.Entry<String, String> req : specialServerMods.entrySet()) {
            String modId = req.getValue();
            if (!modId.isEmpty() && !finalIds.contains(modId)) {
                throw new IOException("Gereken mod kurulamadı: " + modId);
            }
        }
        return installed;
    }

    private static void switchProfile(String id) {
        Profile p = profiles.get(id);
        if (p == null) {
            return;
        }
        activeProfileId = id;
        fabricEnabled = p.fabric;
        saveProfiles();
        if (profileButton != null) {
            profileButton.setText(p.name + " ▼");
        }
        if (fabricToggle != null) {
            suppressFabricEvent = true;
            fabricToggle.setSelected(p.fabric);
            suppressFabricEvent = false;
        }
        scanMods();
        if (statusLabel != null) {
            statusLabel.setText("Profil: " + p.name + (p.fabric ? " (Fabric)" : " (Vanilla)"));
        }
    }

    private static void showProfileMenu() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(new Color(22, 26, 34));
        menu.setBorder(BorderFactory.createLineBorder(new Color(70, 78, 92)));
        for (String id : profileOrder) {
            Profile p = profiles.get(id);
            if (p == null) {
                continue;
            }
            JMenuItem item = new JMenuItem((id.equals(activeProfileId) ? "•  " : "    ") + p.name + "   [" + (p.fabric ? "Fabric" : "Vanilla") + "]");
            item.setFont(uiFont(Font.PLAIN, 12));
            item.setBackground(new Color(22, 26, 34));
            item.setForeground(Color.WHITE);
            item.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            item.addActionListener(e -> switchProfile(id));
            menu.add(item);
        }
        menu.show(profileButton, 0, profileButton.getHeight());
    }

    private static void createBlankProfile() {
        String input = JOptionPane.showInputDialog(frame, "Yeni profil adı:", "Yeni Profil", JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.trim().isEmpty()) {
            return;
        }
        String name = uniqueProfileName(input);
        String id = nextProfileId();
        Profile profile = new Profile(id, name, "profiles/" + id, true);
        try {
            Path dir = root.resolve(profile.dir);
            Files.createDirectories(dir.resolve("mods"));
            Path defaultOptions = runDir.resolve("options.txt");
            if (Files.isRegularFile(defaultOptions)) {
                Files.copy(defaultOptions, dir.resolve("options.txt"), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Profil oluşturulamadı: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }
        profiles.put(id, profile);
        profileOrder.add(id);
        switchProfile(id);
    }

    private static void deleteActiveProfile() {
        Profile p = activeProfile();
        if (p == null) {
            return;
        }
        if ("default".equals(p.id)) {
            JOptionPane.showMessageDialog(frame, "Ana Profil silinemez.", "Profiller", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(
            frame,
            "\"" + p.name + "\" profili ve içindeki dünyalar/modlar silinecek.\nEmin misin?",
            "Profili Sil",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        profiles.remove(p.id);
        profileOrder.remove(p.id);
        Path dir = root.resolve(p.dir.replace('/', File.separatorChar)).toAbsolutePath().normalize();
        Path profilesRoot = root.resolve("profiles").toAbsolutePath().normalize();
        if (dir.startsWith(profilesRoot) && !dir.equals(profilesRoot)) {
            try {
                deleteDirectory(dir);
            } catch (IOException ignored) {
            }
        }
        switchProfile("default");
    }

    private static void deleteDirectory(Path dir) throws IOException {
        if (!Files.exists(dir)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            stream.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            });
        }
    }

    private static void chooseModpack() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Modpack seç (.mrpack)");
        chooser.setFileFilter(new FileNameExtensionFilter("Modrinth modpack (*.mrpack)", "mrpack"));
        String lastDir = props.getProperty("modpackDir", "");
        if (!lastDir.isEmpty()) {
            File dir = new File(lastDir);
            if (dir.isDirectory()) {
                chooser.setCurrentDirectory(dir);
            }
        }
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            File selected = chooser.getSelectedFile();
            props.setProperty("modpackDir", selected.getParent());
            saveProps();
            installModpack(selected.toPath());
        }
    }

    private static void installModpack(Path mrpack) {
        JDialog dialog = new JDialog(frame, "Modpack kuruluyor", true);
        DialogBg panel = new DialogBg();
        panel.setLayout(null);
        panel.setPreferredSize(new Dimension(560, 150));

        JLabel title = new JLabel("MODPACK KURULUYOR");
        title.setForeground(Color.WHITE);
        title.setFont(displayFont(Font.BOLD, 16));
        title.setBounds(24, 20, 500, 24);
        panel.add(title);

        JLabel detail = new JLabel("Hazırlanıyor...");
        detail.setForeground(TEXT_DIM);
        detail.setFont(uiFont(Font.PLAIN, 12));
        detail.setBounds(24, 56, 512, 40);
        panel.add(detail);

        JLabel note = new JLabel("İndirme bitene kadar bu pencereyi kapatma.");
        note.setForeground(new Color(150, 160, 176));
        note.setFont(uiFont(Font.PLAIN, 11));
        note.setBounds(24, 108, 500, 16);
        panel.add(note);

        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(frame);

        String[] created = new String[1];
        Throwable[] failure = new Throwable[1];
        Thread thread = new Thread(() -> {
            try {
                created[0] = doInstallModpack(mrpack, message -> SwingUtilities.invokeLater(() -> detail.setText(message)));
            } catch (Throwable ex) {
                failure[0] = ex;
            }
            SwingUtilities.invokeLater(() -> {
                dialog.dispose();
                if (failure[0] != null) {
                    statusLabel.setText("Modpack kurulamadı");
                    JOptionPane.showMessageDialog(frame, "Modpack kurulamadı: " + failure[0].getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
                } else if (created[0] != null) {
                    switchProfile(created[0]);
                    Profile p = profiles.get(created[0]);
                    statusLabel.setText("Modpack kuruldu: " + (p != null ? p.name : ""));
                    JOptionPane.showMessageDialog(frame, "Modpack kuruldu: " + (p != null ? p.name : "") + "\nProfil hazır ve seçildi.", "Modpack", JOptionPane.INFORMATION_MESSAGE);
                }
            });
        }, "Judycraft-Modpack");
        thread.setDaemon(true);
        thread.start();
        dialog.setVisible(true);
    }

    private static String doInstallModpack(Path mrpack, Consumer<String> progress) throws IOException {
        progress.accept("Modpack okunuyor...");
        try (ZipFile zip = new ZipFile(mrpack.toFile())) {
            ZipEntry indexEntry = zip.getEntry("modrinth.index.json");
            if (indexEntry == null) {
                throw new IOException("Geçersiz modpack: modrinth.index.json bulunamadı");
            }
            String indexJson;
            try (InputStream in = zip.getInputStream(indexEntry)) {
                indexJson = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            Map<String, Object> index = asMap(MiniJson.parse(indexJson));
            if (index == null) {
                throw new IOException("Geçersiz modpack dosyası");
            }
            String packName = str(index, "name", "").trim();
            if (packName.isEmpty()) {
                String fileName = mrpack.getFileName().toString();
                packName = fileName.toLowerCase().endsWith(".mrpack") ? fileName.substring(0, fileName.length() - 7) : fileName;
            }
            Map<String, Object> deps = asMap(index.get("dependencies"));
            if (deps != null) {
                for (String unsupported : new String[]{"neoforge", "forge", "quilt-loader"}) {
                    if (deps.containsKey(unsupported)) {
                        throw new IOException("Sadece Fabric modpackleri destekleniyor (bulunan: " + unsupported + ")");
                    }
                }
                String mc = str(deps, "minecraft", "");
                if (!mc.isEmpty() && !mc.startsWith("26.1")) {
                    throw new IOException("Bu modpack Minecraft " + mc + " için. Launcher 26.1 kullanıyor.");
                }
            }

            String id = nextProfileId();
            Profile profile = new Profile(id, uniqueProfileName(packName), "profiles/" + id, true);
            Path gameDir = root.resolve(profile.dir).normalize();
            profiles.put(id, profile);
            profileOrder.add(id);
            boolean ok = false;
            try {
                Files.createDirectories(gameDir.resolve("mods"));
                progress.accept("Dosyalar çıkarılıyor...");
                Enumeration<? extends ZipEntry> entries = zip.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    if (entry.isDirectory()) {
                        continue;
                    }
                    String name = entry.getName();
                    String rel = null;
                    if (name.startsWith("overrides/")) {
                        rel = name.substring("overrides/".length());
                    } else if (name.startsWith("client-overrides/")) {
                        rel = name.substring("client-overrides/".length());
                    }
                    if (rel == null || rel.isEmpty()) {
                        continue;
                    }
                    Path target = gameDir.resolve(rel).normalize();
                    if (!target.startsWith(gameDir) || target.equals(gameDir)) {
                        continue;
                    }
                    if (target.getParent() != null) {
                        Files.createDirectories(target.getParent());
                    }
                    try (InputStream in = zip.getInputStream(entry)) {
                        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                }

                List<Object> files = asList(index.get("files"));
                int total = 0;
                for (Object fo : files) {
                    Map<String, Object> f = asMap(fo);
                    if (f == null) {
                        continue;
                    }
                    Map<String, Object> env = asMap(f.get("env"));
                    if (env != null && "unsupported".equals(str(env, "client", ""))) {
                        continue;
                    }
                    if (!str(f, "path", "").isEmpty()) {
                        total++;
                    }
                }
                int done = 0;
                for (Object fo : files) {
                    Map<String, Object> f = asMap(fo);
                    if (f == null) {
                        continue;
                    }
                    Map<String, Object> env = asMap(f.get("env"));
                    if (env != null && "unsupported".equals(str(env, "client", ""))) {
                        continue;
                    }
                    String rel = str(f, "path", "");
                    if (rel.isEmpty()) {
                        continue;
                    }
                    Path target = gameDir.resolve(rel).normalize();
                    if (!target.startsWith(gameDir) || target.equals(gameDir)) {
                        continue;
                    }
                    done++;
                    if (Files.isRegularFile(target)) {
                        continue;
                    }
                    List<Object> downloads = asList(f.get("downloads"));
                    if (downloads.isEmpty()) {
                        continue;
                    }
                    Map<String, Object> hashes = asMap(f.get("hashes"));
                    String expectedSha = hashes != null ? str(hashes, "sha1", "") : "";
                    String fileName = target.getFileName() != null ? target.getFileName().toString() : rel;
                    progress.accept("İndiriliyor (" + done + "/" + total + "): " + fileName);
                    Throwable last = null;
                    boolean downloaded = false;
                    for (Object urlObj : downloads) {
                        String url = String.valueOf(urlObj);
                        Path part = target.resolveSibling(fileName + ".part");
                        try {
                            if (target.getParent() != null) {
                                Files.createDirectories(target.getParent());
                            }
                            downloadFile(url, part);
                            if (!expectedSha.isEmpty() && !sha1(part).equalsIgnoreCase(expectedSha)) {
                                throw new IOException("Dosya doğrulanamadı");
                            }
                            Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
                            downloaded = true;
                            break;
                        } catch (Throwable ex) {
                            last = ex;
                            try {
                                Files.deleteIfExists(part);
                            } catch (IOException ignored) {
                            }
                        }
                    }
                    if (!downloaded) {
                        throw new IOException("İndirilemedi: " + rel + (last != null ? " (" + last.getMessage() + ")" : ""));
                    }
                }
                ok = true;
            } finally {
                if (!ok) {
                    profiles.remove(id);
                    profileOrder.remove(id);
                    try {
                        deleteDirectory(gameDir);
                    } catch (IOException ignored) {
                    }
                }
            }
            return id;
        }
    }

    private static int nearestRamOption(int value) {
        int best = RAM_OPTIONS[0];
        for (int option : RAM_OPTIONS) {
            if (Math.abs(option - value) < Math.abs(best - value)) {
                best = option;
            }
        }
        return best;
    }

    private static String ramLabel() {
        return (ramMb / 1024) + " GB";
    }

    private static void cycleRam() {
        int index = 0;
        for (int i = 0; i < RAM_OPTIONS.length; i++) {
            if (RAM_OPTIONS[i] == ramMb) {
                index = i;
                break;
            }
        }
        ramMb = RAM_OPTIONS[(index + 1) % RAM_OPTIONS.length];
        if (ramButton != null) {
            ramButton.setText(ramLabel());
        }
        refreshPlayTab();
    }

    private static void saveProps() {
        props.setProperty("ramMb", String.valueOf(ramMb));
        props.setProperty("customResolution", String.valueOf(resolutionToggle != null && resolutionToggle.isSelected()));
        props.setProperty("width", widthField != null ? widthField.getText().trim() : props.getProperty("width", "1280"));
        props.setProperty("height", heightField != null ? heightField.getText().trim() : props.getProperty("height", "720"));
        props.setProperty("fabricEnabled", String.valueOf(fabricEnabled));
        props.setProperty("specialServerVisible", String.valueOf(specialServerVisible));
        props.setProperty("serverInfoUrl", serverInfoUrl);
        try {
            try (java.io.Writer writer = Files.newBufferedWriter(propsFile, StandardCharsets.UTF_8)) {
                props.store(writer, "Judycraft Launcher");
            }
        } catch (IOException ignored) {
        }
    }

    private static boolean isValidName(String name) {
        return name != null && name.matches("[A-Za-z0-9_]{3,16}");
    }

    private static Path skinFile() {
        return runDir.resolve("skins").resolve("local.png");
    }

    private static Path skinLibraryDir() {
        return runDir.resolve("skins").resolve("library");
    }

    private static Path skinLibraryIndex() {
        return runDir.resolve("skins").resolve("library.txt");
    }

    private static Path modelFile() {
        return runDir.resolve("skin_model.txt");
    }

    private static Path usernameFile() {
        return runDir.resolve("username.txt");
    }

    private static String readUsername() {
        try {
            Path nameFile = usernameFile();
            if (Files.isRegularFile(nameFile)) {
                String name = Files.readString(nameFile, StandardCharsets.UTF_8).trim();
                if (isValidName(name)) {
                    return name;
                }
            }
        } catch (IOException ignored) {
        }
        return "Player";
    }

    private static String readModel() {
        try {
            if (Files.isRegularFile(modelFile())) {
                return Files.readString(modelFile(), StandardCharsets.UTF_8).trim();
            }
        } catch (IOException ignored) {
        }
        return "WIDE";
    }

    private static void writeModel() {
        try {
            Files.createDirectories(runDir);
            Files.writeString(modelFile(), slimModel ? "SLIM" : "WIDE", StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    private static boolean writeUsername(String name) {
        try {
            Files.createDirectories(runDir);
            Files.writeString(usernameFile(), name, StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static void buildUi() {
        currentSkin = loadSkinImage();
        frame = new JFrame("Judycraft 26.1 Launcher");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        launcherPanel = new LauncherPanel();
        launcherPanel.setPreferredSize(new Dimension(900, 600));
        launcherPanel.setLayout(null);

        // Ust sag: kullanici ozeti
        CardPanel summaryCard = new CardPanel(12);
        summaryCard.setBounds(700, 18, 172, 50);
        summaryHead = new HeadPanel(currentSkin);
        summaryHead.setBounds(8, 7, 36, 36);
        summaryCard.add(summaryHead);

        summaryNameLabel = new JLabel(currentUsername);
        summaryNameLabel.setForeground(Color.WHITE);
        summaryNameLabel.setFont(uiFont(Font.BOLD, 13));
        summaryNameLabel.setBounds(50, 6, 114, 18);
        summaryCard.add(summaryNameLabel);

        summarySkinLabel = new JLabel();
        summarySkinLabel.setFont(uiFont(Font.PLAIN, 10));
        summarySkinLabel.setBounds(50, 25, 116, 14);
        summaryCard.add(summarySkinLabel);
        launcherPanel.add(summaryCard);

        // Ust sekmeler
        navPlay = new NavTab("Oyna");
        navPlay.setBounds(32, 76, 74, 34);
        navPlay.addActionListener(e -> showTab("play"));
        launcherPanel.add(navPlay);

        navProfile = new NavTab("Profil");
        navProfile.setBounds(112, 76, 78, 34);
        navProfile.addActionListener(e -> showTab("profile"));
        launcherPanel.add(navProfile);

        navSkin = new NavTab("Skin");
        navSkin.setBounds(196, 76, 56, 34);
        navSkin.addActionListener(e -> showTab("skin"));
        launcherPanel.add(navSkin);

        navMods = new NavTab("Modlar");
        navMods.setBounds(258, 76, 82, 34);
        navMods.addActionListener(e -> showTab("mods"));
        launcherPanel.add(navMods);

        navProfiles = new NavTab("Profiller");
        navProfiles.setBounds(346, 76, 96, 34);
        navProfiles.addActionListener(e -> showTab("profiles"));
        launcherPanel.add(navProfiles);

        navServers = new NavTab("Sunucular");
        navServers.setBounds(448, 76, 94, 34);
        navServers.addActionListener(e -> showTab("servers"));
        launcherPanel.add(navServers);

        navSettings = new NavTab("Ayarlar");
        navSettings.setBounds(550, 76, 86, 34);
        navSettings.addActionListener(e -> showTab("settings"));
        launcherPanel.add(navSettings);

        contentPanel = new JPanel(new CardLayout());
        contentLayout = (CardLayout) contentPanel.getLayout();
        contentPanel.setOpaque(false);
        contentPanel.setBounds(28, 126, 844, 416);
        launcherPanel.add(contentPanel);

        // ===== OYNA SEKMESI =====
        JPanel playPanel = new JPanel(null);
        playPanel.setOpaque(false);

        CardPanel activeCard = new CardPanel(16);
        activeCard.setBounds(0, 0, 392, 416);

        JLabel activeHeader = new JLabel("AKTİF PROFİL");
        activeHeader.setForeground(TEXT_DIM);
        activeHeader.setFont(uiFont(Font.BOLD, 12));
        activeHeader.setBounds(22, 18, 200, 18);
        activeCard.add(activeHeader);

        playProfileNameLabel = new JLabel();
        playProfileNameLabel.setForeground(Color.WHITE);
        playProfileNameLabel.setFont(displayFont(Font.BOLD, 23));
        playProfileNameLabel.setBounds(22, 46, 348, 32);
        activeCard.add(playProfileNameLabel);

        playProfileMetaLabel = new JLabel();
        playProfileMetaLabel.setForeground(TEXT_DIM);
        playProfileMetaLabel.setFont(uiFont(Font.PLAIN, 12));
        playProfileMetaLabel.setBounds(22, 84, 348, 18);
        activeCard.add(playProfileMetaLabel);

        playPreviewPanel = new PlayerPreviewPanel();
        playPreviewPanel.setBounds(288, 128, 82, 196);
        activeCard.add(playPreviewPanel);

        playPlayerNameLabel = new JLabel();
        playPlayerNameLabel.setForeground(Color.WHITE);
        playPlayerNameLabel.setFont(uiFont(Font.BOLD, 18));
        playPlayerNameLabel.setBounds(22, 132, 250, 24);
        activeCard.add(playPlayerNameLabel);

        JLabel playPlayerMode = new JLabel("Çevrimdışı profil");
        playPlayerMode.setForeground(TEXT_DIM);
        playPlayerMode.setFont(uiFont(Font.PLAIN, 11));
        playPlayerMode.setBounds(22, 160, 250, 16);
        activeCard.add(playPlayerMode);

        playPlayerSkinLabel = new JLabel();
        playPlayerSkinLabel.setForeground(TEXT_DIM);
        playPlayerSkinLabel.setFont(uiFont(Font.PLAIN, 12));
        playPlayerSkinLabel.setBounds(22, 180, 256, 18);
        activeCard.add(playPlayerSkinLabel);

        JLabel playNote = new JLabel("<html>Kullanıcı adı, skin ve model tüm profillerde ortaktır.</html>");
        playNote.setForeground(new Color(158, 168, 184));
        playNote.setFont(uiFont(Font.PLAIN, 11));
        playNote.setBounds(22, 240, 250, 36);
        activeCard.add(playNote);

        FlatButton editProfileButton = new FlatButton("Profili Düzenle", new Color(44, 86, 128), new Color(56, 104, 152), new Color(35, 68, 102), Color.WHITE, 8);
        editProfileButton.setFont(uiFont(Font.BOLD, 12));
        editProfileButton.setBounds(22, 346, 164, 42);
        editProfileButton.addActionListener(e -> showTab("profile"));
        activeCard.add(editProfileButton);

        FlatButton manageProfilesButton = new FlatButton("Profilleri Yönet", new Color(34, 38, 48, 235), new Color(47, 53, 66, 245), new Color(26, 29, 36, 245), Color.WHITE, 8);
        manageProfilesButton.setFont(uiFont(Font.BOLD, 12));
        manageProfilesButton.setBounds(198, 346, 172, 42);
        manageProfilesButton.addActionListener(e -> showTab("profiles"));
        activeCard.add(manageProfilesButton);
        playPanel.add(activeCard);

        CardPanel controlsCard = new CardPanel(16);
        controlsCard.setBounds(408, 0, 436, 416);

        JLabel controlsHeader = new JLabel("OYUNA BAŞLA");
        controlsHeader.setForeground(TEXT_DIM);
        controlsHeader.setFont(uiFont(Font.BOLD, 12));
        controlsHeader.setBounds(24, 18, 260, 18);
        controlsCard.add(controlsHeader);

        playRamSummary = new JLabel();
        playRamSummary.setForeground(Color.WHITE);
        playRamSummary.setFont(uiFont(Font.PLAIN, 15));
        playRamSummary.setBounds(24, 64, 388, 22);
        controlsCard.add(playRamSummary);

        playResSummary = new JLabel();
        playResSummary.setForeground(Color.WHITE);
        playResSummary.setFont(uiFont(Font.PLAIN, 15));
        playResSummary.setBounds(24, 96, 388, 22);
        controlsCard.add(playResSummary);

        playFabricSummary = new JLabel();
        playFabricSummary.setForeground(Color.WHITE);
        playFabricSummary.setFont(uiFont(Font.PLAIN, 15));
        playFabricSummary.setBounds(24, 128, 388, 22);
        controlsCard.add(playFabricSummary);

        JLabel launchNote = new JLabel("Fabric ve modlar profil başına kaydedilir.");
        launchNote.setForeground(new Color(150, 160, 176));
        launchNote.setFont(uiFont(Font.PLAIN, 11));
        launchNote.setBounds(24, 198, 388, 36);
        controlsCard.add(launchNote);

        launchButton = new FlatButton("OYUNA BAŞLA", new Color(72, 172, 92), new Color(88, 196, 110), new Color(54, 138, 72), Color.WHITE, 14);
        launchButton.setFont(displayFont(Font.BOLD, 23));
        launchButton.setBounds(24, 286, 388, 88);
        launchButton.addActionListener(e -> onLaunch());
        controlsCard.add(launchButton);
        playPanel.add(controlsCard);
        contentPanel.add(playPanel, "play");

        // ===== PROFIL SEKMESI =====
        JPanel profilePanel = new JPanel(null);
        profilePanel.setOpaque(false);

        CardPanel previewCard = new CardPanel(16);
        previewCard.setBounds(0, 0, 260, 416);

        JLabel previewHeader = new JLabel("GÖRÜNÜM");
        previewHeader.setForeground(TEXT_DIM);
        previewHeader.setFont(uiFont(Font.BOLD, 12));
        previewHeader.setBounds(20, 18, 180, 18);
        previewCard.add(previewHeader);

        previewPanel = new PlayerPreviewPanel();
        previewPanel.setBounds(52, 48, 156, 272);
        previewCard.add(previewPanel);

        editorNameLabel = new JLabel(currentUsername);
        editorNameLabel.setForeground(Color.WHITE);
        editorNameLabel.setFont(uiFont(Font.BOLD, 15));
        editorNameLabel.setHorizontalAlignment(JLabel.CENTER);
        editorNameLabel.setBounds(20, 332, 220, 22);
        previewCard.add(editorNameLabel);

        JLabel editorModeLabel = new JLabel("Çevrimdışı görünüm");
        editorModeLabel.setForeground(TEXT_DIM);
        editorModeLabel.setFont(uiFont(Font.PLAIN, 11));
        editorModeLabel.setHorizontalAlignment(JLabel.CENTER);
        editorModeLabel.setBounds(20, 356, 220, 16);
        previewCard.add(editorModeLabel);
        profilePanel.add(previewCard);

        CardPanel identityCard = new CardPanel(16);
        identityCard.setBounds(276, 0, 568, 416);

        JLabel identityHeader = new JLabel("KİMLİK VE SKIN");
        identityHeader.setForeground(TEXT_DIM);
        identityHeader.setFont(uiFont(Font.BOLD, 12));
        identityHeader.setBounds(24, 18, 240, 18);
        identityCard.add(identityHeader);

        JLabel autoSave = new JLabel("Değişiklikler otomatik kaydedilir");
        autoSave.setForeground(new Color(150, 160, 176));
        autoSave.setFont(uiFont(Font.PLAIN, 11));
        autoSave.setHorizontalAlignment(JLabel.RIGHT);
        autoSave.setBounds(330, 20, 214, 16);
        identityCard.add(autoSave);

        JLabel nameLabel = new JLabel("Kullanıcı adı");
        nameLabel.setForeground(TEXT_DIM);
        nameLabel.setFont(uiFont(Font.PLAIN, 12));
        nameLabel.setBounds(24, 58, 300, 18);
        identityCard.add(nameLabel);

        nameField = new DarkTextField(currentUsername);
        nameField.setHorizontalAlignment(JTextField.LEFT);
        nameField.setFont(uiFont(Font.BOLD, 15));
        nameField.setBounds(24, 80, 300, 40);
        if (nameField.getDocument() instanceof AbstractDocument doc) {
            doc.setDocumentFilter(new DocumentFilter() {
                @Override
                public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                    if (string == null) {
                        return;
                    }
                    String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                    int keep = Math.min(string.length(), Math.max(0, 16 - current.length()));
                    fb.insertString(offset, string.substring(0, keep), attr);
                }

                @Override
                public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                    String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                    String replacement = text == null ? "" : text;
                    int newLength = current.length() - length + replacement.length();
                    if (newLength > 16) {
                        replacement = replacement.substring(0, Math.max(0, 16 - (current.length() - length)));
                    }
                    fb.replace(offset, length, replacement, attrs);
                }
            });
        }
        identityCard.add(nameField);

        nameHint = new JLabel("3-16 karakter: harf, sayı veya _");
        nameHint.setForeground(TEXT_DIM);
        nameHint.setFont(uiFont(Font.PLAIN, 11));
        nameHint.setBounds(24, 126, 420, 16);
        identityCard.add(nameHint);

        JLabel skinLabel = new JLabel("Skin");
        skinLabel.setForeground(TEXT_DIM);
        skinLabel.setFont(uiFont(Font.PLAIN, 12));
        skinLabel.setBounds(24, 160, 200, 18);
        identityCard.add(skinLabel);

        skinStatusLabel = new JLabel();
        skinStatusLabel.setForeground(Color.WHITE);
        skinStatusLabel.setFont(uiFont(Font.PLAIN, 13));
        skinStatusLabel.setBounds(24, 182, 480, 22);
        identityCard.add(skinStatusLabel);

        FlatButton chooseSkinButton = new FlatButton("Skin Seç...", new Color(44, 86, 128), new Color(56, 104, 152), new Color(35, 68, 102), Color.WHITE, 8);
        chooseSkinButton.setFont(uiFont(Font.BOLD, 13));
        chooseSkinButton.setBounds(24, 216, 140, 40);
        chooseSkinButton.setToolTipText("64x64 veya 64x32 PNG skin dosyası seç");
        chooseSkinButton.addActionListener(e -> chooseSkin());
        identityCard.add(chooseSkinButton);

        FlatButton librarySkinButton = new FlatButton("Kütüphane", new Color(44, 86, 128), new Color(56, 104, 152), new Color(35, 68, 102), Color.WHITE, 8);
        librarySkinButton.setFont(uiFont(Font.BOLD, 13));
        librarySkinButton.setBounds(172, 216, 132, 40);
        librarySkinButton.setToolTipText("İndirdiğin skinler arasından seç");
        librarySkinButton.addActionListener(e -> openSkinLibrary());
        identityCard.add(librarySkinButton);

        FlatButton removeSkinButton = new FlatButton("Kaldır", new Color(52, 44, 46, 235), new Color(78, 55, 58, 245), new Color(40, 33, 35, 245), Color.WHITE, 8);
        removeSkinButton.setFont(uiFont(Font.BOLD, 13));
        removeSkinButton.setBounds(312, 216, 84, 40);
        removeSkinButton.addActionListener(e -> removeSkin());
        identityCard.add(removeSkinButton);

        modelButton = new FlatButton("", new Color(34, 38, 48, 235), new Color(47, 53, 66, 245), new Color(26, 29, 36, 245), Color.WHITE, 8);
        modelButton.setFont(uiFont(Font.BOLD, 13));
        modelButton.setBounds(24, 272, 280, 40);
        modelButton.setToolTipText("Geniş (4px) ve ince (3px) kol modeli arasında geçiş yap");
        modelButton.addActionListener(e -> toggleModel());
        identityCard.add(modelButton);

        JLabel identityNote = new JLabel("<html>Skin yalnızca sende görünür. Geniş model 4 px, ince model 3 px kol kullanır.<br>Kullanıcı adı, skin ve model tüm oyun profillerinde ortaktır.</html>");
        identityNote.setForeground(new Color(158, 168, 184));
        identityNote.setFont(uiFont(Font.PLAIN, 11));
        identityNote.setBounds(24, 330, 520, 56);
        identityCard.add(identityNote);
        profilePanel.add(identityCard);
        contentPanel.add(profilePanel, "profile");

        // ===== SKIN SEKMESI =====
        JPanel skinPanel = new JPanel(null);
        skinPanel.setOpaque(false);

        CardPanel skinCard = new CardPanel(16);
        skinCard.setBounds(0, 0, 844, 416);

        JLabel skinHeader = new JLabel("SKİN GALERİSİ");
        skinHeader.setForeground(TEXT_DIM);
        skinHeader.setFont(uiFont(Font.BOLD, 12));
        skinHeader.setBounds(22, 14, 260, 18);
        skinCard.add(skinHeader);

        skinRefreshButton = new FlatButton("Yenile", new Color(34, 38, 48, 235), new Color(47, 53, 66, 245), new Color(26, 29, 36, 245), Color.WHITE, 8);
        skinRefreshButton.setFont(uiFont(Font.BOLD, 12));
        skinRefreshButton.setBounds(636, 10, 80, 32);
        skinRefreshButton.setToolTipText("Listeyi yenile");
        skinRefreshButton.addActionListener(e -> loadSkinStore(false));
        skinCard.add(skinRefreshButton);

        skinMoreButton = new FlatButton("Daha Fazla", new Color(44, 86, 128), new Color(56, 104, 152), new Color(35, 68, 102), Color.WHITE, 8);
        skinMoreButton.setFont(uiFont(Font.BOLD, 12));
        skinMoreButton.setBounds(724, 10, 100, 32);
        skinMoreButton.setToolTipText("Daha fazla skin yükle");
        skinMoreButton.addActionListener(e -> loadSkinStore(true));
        skinCard.add(skinMoreButton);

        skinSearchField = new DarkTextField("");
        skinSearchField.setHorizontalAlignment(JTextField.LEFT);
        skinSearchField.setFont(uiFont(Font.PLAIN, 13));
        skinSearchField.setBounds(22, 40, 250, 34);
        skinSearchField.addActionListener(e -> loadSkinStore(false));
        skinCard.add(skinSearchField);

        FlatButton skinSearchButton = new FlatButton("Ara", new Color(44, 86, 128), new Color(56, 104, 152), new Color(35, 68, 102), Color.WHITE, 8);
        skinSearchButton.setFont(uiFont(Font.BOLD, 12));
        skinSearchButton.setBounds(280, 40, 70, 34);
        skinSearchButton.setToolTipText("Skin ara (ad veya etiket)");
        skinSearchButton.addActionListener(e -> loadSkinStore(false));
        skinCard.add(skinSearchButton);

        skinClearButton = new FlatButton("Temizle", new Color(34, 38, 48, 235), new Color(47, 53, 66, 245), new Color(26, 29, 36, 245), Color.WHITE, 8);
        skinClearButton.setFont(uiFont(Font.BOLD, 12));
        skinClearButton.setBounds(358, 40, 94, 34);
        skinClearButton.setToolTipText("Aramayı temizle ve yeni skinlere dön");
        skinClearButton.addActionListener(e -> {
            if (skinSearchField != null) {
                skinSearchField.setText("");
            }
            loadSkinStore(false);
        });
        skinCard.add(skinClearButton);

        JLabel skinSearchHint = new JLabel("Ad veya etiket yaz (ör. zombie, anime, ejderha)");
        skinSearchHint.setForeground(new Color(140, 150, 166));
        skinSearchHint.setFont(uiFont(Font.PLAIN, 11));
        skinSearchHint.setBounds(466, 50, 360, 16);
        skinCard.add(skinSearchHint);

        skinStoreStatus = new JLabel(" ");
        skinStoreStatus.setForeground(new Color(150, 160, 176));
        skinStoreStatus.setFont(uiFont(Font.PLAIN, 11));
        skinStoreStatus.setBounds(22, 80, 780, 14);
        skinCard.add(skinStoreStatus);

        skinStoreGrid = new SkinStoreGrid();
        skinStoreScroll = new JScrollPane(skinStoreGrid, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        skinStoreScroll.setBounds(20, 98, 804, 298);
        skinStoreScroll.setOpaque(false);
        skinStoreScroll.setBorder(BorderFactory.createEmptyBorder());
        skinStoreScroll.getViewport().setOpaque(false);
        skinStoreScroll.getViewport().setBackground(new Color(0, 0, 0, 0));
        skinStoreScroll.getVerticalScrollBar().setUnitIncrement(48);
        skinStoreScroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        skinCard.add(skinStoreScroll);
        skinPanel.add(skinCard);
        contentPanel.add(skinPanel, "skin");
        skinStoreGrid.updateItems();
        updateSkinStoreButtons();

        // ===== MODLAR SEKMESI =====
        JPanel modsPanel = new JPanel(null);
        modsPanel.setOpaque(false);

        CardPanel modsCard = new CardPanel(16);
        modsCard.setBounds(0, 0, 844, 416);

        JLabel modsHeader = new JLabel("MODLAR (FABRIC)");
        modsHeader.setForeground(TEXT_DIM);
        modsHeader.setFont(uiFont(Font.BOLD, 12));
        modsHeader.setBounds(22, 18, 220, 18);
        modsCard.add(modsHeader);

        modsInfoLabel = new JLabel();
        modsInfoLabel.setForeground(TEXT_DIM);
        modsInfoLabel.setFont(uiFont(Font.PLAIN, 12));
        modsInfoLabel.setBounds(504, 54, 220, 22);
        modsCard.add(modsInfoLabel);

        FlatButton browserButton = new FlatButton("Mod Ara / İndir...", new Color(44, 86, 128), new Color(56, 104, 152), new Color(35, 68, 102), Color.WHITE, 8);
        browserButton.setFont(uiFont(Font.BOLD, 12));
        browserButton.setBounds(22, 46, 162, 38);
        browserButton.setToolTipText("Modrinth'ten 26.1 + Fabric uyumlu mod ara ve indir");
        browserButton.addActionListener(e -> openModBrowser());
        modsCard.add(browserButton);

        FlatButton updateButton = new FlatButton("Güncelle", new Color(34, 38, 48, 235), new Color(47, 53, 66, 245), new Color(26, 29, 36, 245), Color.WHITE, 8);
        updateButton.setFont(uiFont(Font.BOLD, 12));
        updateButton.setBounds(192, 46, 96, 38);
        updateButton.setToolTipText("Kurulu modlar için güncelleme kontrol et");
        updateButton.addActionListener(e -> checkModUpdates());
        modsCard.add(updateButton);

        FlatButton openModsButton = new FlatButton("Klasörü Aç", new Color(34, 38, 48, 235), new Color(47, 53, 66, 245), new Color(26, 29, 36, 245), Color.WHITE, 8);
        openModsButton.setFont(uiFont(Font.BOLD, 12));
        openModsButton.setBounds(296, 46, 120, 38);
        openModsButton.setToolTipText("Aktif profilin mods klasörünü açar");
        openModsButton.addActionListener(e -> openModsFolder());
        modsCard.add(openModsButton);

        FlatButton refreshModsButton = new FlatButton("Yenile", new Color(34, 38, 48, 235), new Color(47, 53, 66, 245), new Color(26, 29, 36, 245), Color.WHITE, 8);
        refreshModsButton.setFont(uiFont(Font.BOLD, 12));
        refreshModsButton.setBounds(424, 46, 70, 38);
        refreshModsButton.setToolTipText("Mod listesini yenile");
        refreshModsButton.addActionListener(e -> {
            scanMods();
            statusLabel.setText("Mod listesi yenilendi");
        });
        modsCard.add(refreshModsButton);

        modListPanel = new ModListPanel();
        JScrollPane modScroll = new JScrollPane(modListPanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        modScroll.setBounds(22, 100, 800, 294);
        modScroll.setOpaque(false);
        modScroll.setBorder(BorderFactory.createEmptyBorder());
        modScroll.getViewport().setOpaque(false);
        modScroll.getViewport().setBackground(new Color(0, 0, 0, 0));
        modScroll.getVerticalScrollBar().setUnitIncrement(42);
        modScroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        modsCard.add(modScroll);
        modsPanel.add(modsCard);
        contentPanel.add(modsPanel, "mods");

        // ===== PROFILLER SEKMESI =====
        JPanel profilesPanel = new JPanel(null);
        profilesPanel.setOpaque(false);

        CardPanel profilesCard = new CardPanel(16);
        profilesCard.setBounds(0, 0, 844, 416);

        JLabel profilesHeader = new JLabel("OYUN PROFİLLERİ");
        profilesHeader.setForeground(TEXT_DIM);
        profilesHeader.setFont(uiFont(Font.BOLD, 12));
        profilesHeader.setBounds(22, 18, 240, 18);
        profilesCard.add(profilesHeader);

        JLabel profilesDesc = new JLabel("Her profilin kendi modları, dünyaları ve ayarları vardır. Kullanıcı adı ve skin ortaktır.");
        profilesDesc.setForeground(new Color(150, 160, 176));
        profilesDesc.setFont(uiFont(Font.PLAIN, 11));
        profilesDesc.setBounds(22, 44, 780, 16);
        profilesCard.add(profilesDesc);

        profileListPanel = new ProfileListPanel();
        JScrollPane profileScroll = new JScrollPane(profileListPanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        profileScroll.setBounds(22, 76, 800, 254);
        profileScroll.setOpaque(false);
        profileScroll.setBorder(BorderFactory.createEmptyBorder());
        profileScroll.getViewport().setOpaque(false);
        profileScroll.getViewport().setBackground(new Color(0, 0, 0, 0));
        profileScroll.getVerticalScrollBar().setUnitIncrement(64);
        profileScroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        profilesCard.add(profileScroll);

        FlatButton newProfileButton = new FlatButton("+ Yeni Profil", new Color(44, 86, 128), new Color(56, 104, 152), new Color(35, 68, 102), Color.WHITE, 8);
        newProfileButton.setFont(uiFont(Font.BOLD, 12));
        newProfileButton.setBounds(22, 350, 150, 42);
        newProfileButton.setToolTipText("Boş bir oyun profili oluştur");
        newProfileButton.addActionListener(e -> createBlankProfile());
        profilesCard.add(newProfileButton);

        FlatButton modpackButton = new FlatButton("Modpack Kur (.mrpack)", new Color(44, 86, 128), new Color(56, 104, 152), new Color(35, 68, 102), Color.WHITE, 8);
        modpackButton.setFont(uiFont(Font.BOLD, 12));
        modpackButton.setBounds(184, 350, 210, 42);
        modpackButton.setToolTipText("Modrinth .mrpack dosyasından yeni profil kur");
        modpackButton.addActionListener(e -> chooseModpack());
        profilesCard.add(modpackButton);

        FlatButton deleteProfileButton = new FlatButton("Sil", new Color(52, 44, 46, 235), new Color(78, 55, 58, 245), new Color(40, 33, 35, 245), Color.WHITE, 8);
        deleteProfileButton.setFont(uiFont(Font.BOLD, 12));
        deleteProfileButton.setBounds(406, 350, 90, 42);
        deleteProfileButton.setToolTipText("Aktif profili sil (Ana Profil hariç)");
        deleteProfileButton.addActionListener(e -> deleteActiveProfile());
        profilesCard.add(deleteProfileButton);

        JLabel profilesHint = new JLabel("Silmek istediğin profili önce seç.");
        profilesHint.setForeground(new Color(150, 160, 176));
        profilesHint.setFont(uiFont(Font.PLAIN, 11));
        profilesHint.setBounds(516, 361, 300, 18);
        profilesCard.add(profilesHint);
        profilesPanel.add(profilesCard);
        contentPanel.add(profilesPanel, "profiles");

        // ===== SUNUCULAR SEKMESI =====
        JPanel serversPanel = new JPanel(null);
        serversPanel.setOpaque(false);

        CardPanel serversCard = new CardPanel(16);
        serversCard.setBounds(0, 0, 844, 416);

        JLabel serversHeader = new JLabel("ÖZEL SUNUCU");
        serversHeader.setForeground(TEXT_DIM);
        serversHeader.setFont(uiFont(Font.BOLD, 12));
        serversHeader.setBounds(22, 18, 240, 18);
        serversCard.add(serversHeader);

        JLabel serversDesc = new JLabel("Judycraft özel sunucusudur. Sunucu bilgileri launcher her açıldığında uzak dosyadan kontrol edilir ve oyunun sunucu listesi yenilenir.");
        serversDesc.setForeground(new Color(150, 160, 176));
        serversDesc.setFont(uiFont(Font.PLAIN, 11));
        serversDesc.setBounds(22, 44, 780, 16);
        serversCard.add(serversDesc);

        CardPanel serverBox = new CardPanel(12);
        serverBox.setBounds(22, 84, 800, 134);
        ServerCoverPanel serverCoverPanel = new ServerCoverPanel();
        serverCoverPanel.setBounds(18, 18, 176, 99);
        serverBox.add(serverCoverPanel);
        JLabel serverDot = new JLabel("●");
        serverDotLabel = serverDot;
        serverDot.setForeground(ACCENT);
        serverDot.setFont(uiFont(Font.PLAIN, 16));
        serverDot.setBounds(210, 17, 16, 20);
        serverBox.add(serverDot);

        JLabel serverName = new JLabel(specialServerName);
        serverNameLabel = serverName;
        serverName.setForeground(Color.WHITE);
        serverName.setFont(displayFont(Font.BOLD, 22));
        serverName.setBounds(230, 12, 290, 32);
        serverBox.add(serverName);

        JLabel serverDescription = new JLabel(specialServerDescription);
        serverDescriptionLabel = serverDescription;
        serverDescription.setForeground(new Color(134, 232, 152));
        serverDescription.setFont(uiFont(Font.PLAIN, 12));
        serverDescription.setBounds(212, 46, 390, 18);
        serverBox.add(serverDescription);

        JLabel serverAddress = new JLabel(specialServerAddress);
        serverAddressLabel = serverAddress;
        serverAddress.setForeground(new Color(158, 168, 184));
        serverAddress.setFont(uiFont(Font.PLAIN, 12));
        serverAddress.setBounds(212, 68, 320, 18);
        serverBox.add(serverAddress);

        serverStatusLabel = new JLabel("Durum kontrol ediliyor...");
        serverStatusLabel.setForeground(new Color(158, 168, 184));
        serverStatusLabel.setFont(uiFont(Font.PLAIN, 12));
        serverStatusLabel.setBounds(212, 92, 420, 18);
        serverBox.add(serverStatusLabel);

        JLabel serverBadge = new JLabel();
        serverBadgeLabel = serverBadge;
        serverBadge.setForeground(ACCENT);
        serverBadge.setFont(uiFont(Font.BOLD, 11));
        serverBadge.setHorizontalAlignment(JLabel.RIGHT);
        serverBadge.setBounds(540, 18, 238, 22);
        updateSpecialServerLabels();
        serverBox.add(serverBadge);
        serversCard.add(serverBox);

        specialServerRequirementLabel = new JLabel();
        specialServerRequirementLabel.setForeground(new Color(158, 168, 184));
        specialServerRequirementLabel.setFont(uiFont(Font.PLAIN, 11));
        specialServerRequirementLabel.setBounds(22, 228, 790, 34);
        serversCard.add(specialServerRequirementLabel);

        JLabel visibilityLabel = new JLabel("GÖRÜNÜRLÜK");
        visibilityLabel.setForeground(TEXT_DIM);
        visibilityLabel.setFont(uiFont(Font.BOLD, 12));
        visibilityLabel.setBounds(22, 264, 240, 18);
        serversCard.add(visibilityLabel);

        specialServerToggle = new ToggleButton("Oyun içi sunucu listesinde göster");
        specialServerToggle.setSelected(specialServerVisible);
        specialServerToggle.setForeground(Color.WHITE);
        specialServerToggle.setFont(uiFont(Font.PLAIN, 14));
        specialServerToggle.setBounds(22, 288, 360, 44);
        specialServerToggle.setToolTipText("Açıkken judycraft oyunun sunucu listesinde en üstte görünür; kapalıyken gizlenir");
        specialServerToggle.addActionListener(e -> setSpecialServerVisible(specialServerToggle.isSelected()));
        serversCard.add(specialServerToggle);

        specialServerStateLabel = new JLabel();
        specialServerStateLabel.setFont(uiFont(Font.BOLD, 12));
        specialServerStateLabel.setBounds(398, 300, 320, 20);
        serversCard.add(specialServerStateLabel);
        updateSpecialServerStateLabel();

        JLabel serversNote = new JLabel("<html>Açıkken judycraft yalnızca Fabric ile başlatıldığında en üstte görünür; oyun içinden düzenlenemez veya silinemez.<br>Gereken modlar eksikse oyuna başlarken otomatik indirilir. Kapalıyken judycraft gizlenir; kendi eklediğin sunucular normal çalışır.</html>");
        serversNote.setForeground(new Color(158, 168, 184));
        serversNote.setFont(uiFont(Font.PLAIN, 11));
        serversNote.setBounds(22, 350, 790, 50);
        serversCard.add(serversNote);
        serversPanel.add(serversCard);
        contentPanel.add(serversPanel, "servers");

        // ===== AYARLAR SEKMESI =====
        JPanel settingsPanel = new JPanel(null);
        settingsPanel.setOpaque(false);

        CardPanel startCard = new CardPanel(16);
        startCard.setBounds(0, 0, 460, 416);

        JLabel startHeader = new JLabel("BAŞLATMA AYARLARI");
        startHeader.setForeground(TEXT_DIM);
        startHeader.setFont(uiFont(Font.BOLD, 12));
        startHeader.setBounds(24, 18, 260, 18);
        startCard.add(startHeader);

        JLabel ramText = new JLabel("Bellek");
        ramText.setForeground(TEXT_DIM);
        ramText.setFont(uiFont(Font.PLAIN, 14));
        ramText.setBounds(24, 68, 80, 20);
        startCard.add(ramText);

        ramButton = new FlatButton(ramLabel(), new Color(34, 38, 48, 235), new Color(47, 53, 66, 245), new Color(26, 29, 36, 245), Color.WHITE, 10);
        ramButton.setFont(uiFont(Font.BOLD, 16));
        ramButton.setBounds(112, 58, 122, 42);
        ramButton.setToolTipText("Bellek miktarını değiştirmek için tıkla");
        ramButton.addActionListener(e -> cycleRam());
        startCard.add(ramButton);

        JLabel ramHint = new JLabel("Tıkla ve değiştir");
        ramHint.setForeground(new Color(150, 160, 176));
        ramHint.setFont(uiFont(Font.PLAIN, 11));
        ramHint.setBounds(248, 69, 170, 18);
        startCard.add(ramHint);

        boolean customRes = "true".equalsIgnoreCase(props.getProperty("customResolution", "false"));
        resolutionToggle = new ToggleButton("Özel çözünürlük");
        resolutionToggle.setSelected(customRes);
        resolutionToggle.setForeground(Color.WHITE);
        resolutionToggle.setFont(uiFont(Font.PLAIN, 14));
        resolutionToggle.setBounds(24, 124, 198, 42);
        startCard.add(resolutionToggle);

        widthField = new DarkTextField(props.getProperty("width", "1280"));
        widthField.setBounds(238, 124, 72, 42);
        startCard.add(widthField);

        JLabel times = new JLabel("×");
        times.setForeground(TEXT_DIM);
        times.setFont(uiFont(Font.BOLD, 16));
        times.setHorizontalAlignment(JLabel.CENTER);
        times.setBounds(312, 127, 16, 30);
        startCard.add(times);

        heightField = new DarkTextField(props.getProperty("height", "720"));
        heightField.setBounds(330, 124, 72, 42);
        startCard.add(heightField);

        Runnable updateResFields = () -> {
            boolean enabled = resolutionToggle.isSelected();
            widthField.setEnabled(enabled);
            heightField.setEnabled(enabled);
        };
        resolutionToggle.addActionListener(e -> updateResFields.run());
        updateResFields.run();

        fabricToggle = new ToggleButton("Fabric ile başlat");
        fabricToggle.setSelected(fabricEnabled);
        fabricToggle.setForeground(Color.WHITE);
        fabricToggle.setFont(uiFont(Font.PLAIN, 14));
        fabricToggle.setBounds(24, 194, 260, 42);
        fabricToggle.setToolTipText("Fabric Loader ile başlatır; modlar aktif profilin mods klasöründen yüklenir");
        fabricToggle.addActionListener(e -> {
            if (suppressFabricEvent) {
                return;
            }
            fabricEnabled = fabricToggle.isSelected();
            Profile p = activeProfile();
            if (p != null) {
                p.fabric = fabricEnabled;
                saveProfiles();
            }
            saveProps();
            updateModsInfo();
            refreshPlayTab();
            syncSpecialServerToProfiles();
            updateSpecialServerStateLabel();
        });
        startCard.add(fabricToggle);

        JLabel fabricHint = new JLabel("Modlar aktif profilin mods klasöründen yüklenir.");
        fabricHint.setForeground(new Color(150, 160, 176));
        fabricHint.setFont(uiFont(Font.PLAIN, 11));
        fabricHint.setBounds(24, 250, 400, 18);
        startCard.add(fabricHint);

        JLabel settingsNote = new JLabel("<html>Bellek ve çözünürlük değişiklikleri hemen kaydedilir.<br>Fabric ayarı profil başına kaydedilir.</html>");
        settingsNote.setForeground(new Color(150, 160, 176));
        settingsNote.setFont(uiFont(Font.PLAIN, 11));
        settingsNote.setBounds(24, 330, 410, 46);
        startCard.add(settingsNote);
        settingsPanel.add(startCard);

        CardPanel updateCard = new CardPanel(16);
        updateCard.setBounds(476, 0, 368, 416);

        JLabel updateHeader = new JLabel("GÜNCELLEME");
        updateHeader.setForeground(TEXT_DIM);
        updateHeader.setFont(uiFont(Font.BOLD, 12));
        updateHeader.setBounds(24, 18, 260, 18);
        updateCard.add(updateHeader);

        JLabel versionText = new JLabel("Launcher sürümü");
        versionText.setForeground(TEXT_DIM);
        versionText.setFont(uiFont(Font.PLAIN, 14));
        versionText.setBounds(24, 64, 200, 20);
        updateCard.add(versionText);

        JLabel versionValue = new JLabel(LAUNCHER_VERSION);
        versionValue.setForeground(Color.WHITE);
        versionValue.setFont(uiFont(Font.BOLD, 16));
        versionValue.setBounds(24, 88, 200, 22);
        updateCard.add(versionValue);

        updateStatusLabel = new JLabel("Güncelleme kontrol ediliyor...");
        updateStatusLabel.setForeground(TEXT_DIM);
        updateStatusLabel.setFont(uiFont(Font.PLAIN, 12));
        updateStatusLabel.setBounds(24, 130, 320, 46);
        updateCard.add(updateStatusLabel);

        updateCheckButton = new FlatButton("Güncellemeyi Kontrol Et", new Color(34, 38, 48, 235), new Color(47, 53, 66, 245), new Color(26, 29, 36, 245), Color.WHITE, 8);
        updateCheckButton.setFont(uiFont(Font.BOLD, 13));
        updateCheckButton.setBounds(24, 194, 320, 44);
        updateCheckButton.setToolTipText("GitHub'daki en son launcher sürümünü kontrol et");
        updateCheckButton.addActionListener(e -> checkForUpdates(true));
        updateCard.add(updateCheckButton);

        updateNowButton = new FlatButton("Güncelle ve Yeniden Başlat", new Color(72, 172, 92), new Color(88, 196, 110), new Color(54, 138, 72), Color.WHITE, 8);
        updateNowButton.setFont(uiFont(Font.BOLD, 14));
        updateNowButton.setBounds(24, 250, 320, 48);
        updateNowButton.setToolTipText("Yeni sürümü indir, launcher'ı güncelle ve yeniden başlat");
        updateNowButton.setEnabled(false);
        updateNowButton.addActionListener(e -> installUpdate());
        updateCard.add(updateNowButton);

        JLabel updateNote = new JLabel("<html>Launcher her açılışta GitHub'daki sürümü kontrol eder.<br>Yeni sürüm varsa buradan tek tıkla güncellenir.</html>");
        updateNote.setForeground(new Color(150, 160, 176));
        updateNote.setFont(uiFont(Font.PLAIN, 11));
        updateNote.setBounds(24, 326, 320, 54);
        updateCard.add(updateNote);
        settingsPanel.add(updateCard);
        contentPanel.add(settingsPanel, "settings");

        // Alt durum cubugu
        statusLabel = new JLabel("Hazır • Ayarlar otomatik kaydedilir");
        statusLabel.setForeground(TEXT_DIM);
        statusLabel.setFont(uiFont(Font.PLAIN, 11));
        statusLabel.setBounds(32, 566, 560, 18);
        launcherPanel.add(statusLabel);

        JLabel hint = new JLabel("Kullanıcı adı ve skin tüm profillerde ortaktır");
        hint.setForeground(new Color(150, 160, 176, 200));
        hint.setFont(uiFont(Font.PLAIN, 11));
        hint.setHorizontalAlignment(JLabel.RIGHT);
        hint.setBounds(600, 566, 272, 18);
        launcherPanel.add(hint);

        nameField.getDocument().addDocumentListener(new DocumentListener() {
            private void changed() {
                onNameChanged();
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                changed();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                changed();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                changed();
            }
        });

        refreshSkinUi();
        updateNameHint();
        updateLaunchEnabled();
        scanMods();
        showTab("play");

        Image icon = loadResourceImage("/icon.png");
        if (icon == null) {
            icon = loadImageFile(gameDataRoot.resolve("assets-26.1").resolve("icons").resolve("icon_128x128.png"));
        }
        if (icon != null) {
            frame.setIconImage(icon);
        }
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (isValidName(currentUsername)) {
                    writeUsername(currentUsername);
                }
                saveProps();
            }
        });
        frame.setContentPane(launcherPanel);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        launcherPanel.startAnimation();
        checkForUpdates(false);
        startServerStatusUpdates();
    }

    private static String serverStatusUrl() {
        String u = serverInfoUrl;
        if (u == null || u.isEmpty()) {
            return "";
        }
        int q = u.indexOf('?');
        String base = q >= 0 ? u.substring(0, q) : u;
        if (base.endsWith("/api/server-info")) {
            return base.substring(0, base.length() - "/api/server-info".length()) + "/api/status";
        }
        if (base.endsWith("/api/status")) {
            return base;
        }
        return "";
    }

    private static String apiBaseUrl() {
        String status = serverStatusUrl();
        if (status.endsWith("/api/status")) {
            return status.substring(0, status.length() - "/api/status".length());
        }
        return "";
    }

    private static void startServerStatusUpdates() {
        if (serverStatusUrl().isEmpty()) {
            return;
        }
        refreshServerStatus();
        serverStatusTimer = new Timer(30000, e -> refreshServerStatus());
        serverStatusTimer.start();
    }

    private static int parseIntField(String json, String key) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)").matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    private static void refreshServerStatus() {
        String url = serverStatusUrl();
        if (url.isEmpty() || serverStatusLoading) {
            return;
        }
        serverStatusLoading = true;
        Thread t = new Thread(() -> {
            boolean online = false;
            int count = 0;
            int max = 0;
            List<String> names = new ArrayList<>();
            try {
                HttpURLConnection c = openConnection(url, 2500, 2500);
                c.setRequestProperty("Accept", "application/json");
                int code = c.getResponseCode();
                if (code >= 200 && code < 300) {
                    String body;
                    try (InputStream in = c.getInputStream()) {
                        body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    }
                    online = body.matches("(?s).*\"online\"\\s*:\\s*true.*");
                    int pi = body.indexOf("\"players\"");
                    String pblock = pi >= 0 ? body.substring(pi) : "";
                    count = parseIntField(pblock, "online");
                    max = parseIntField(pblock, "max");
                    int ai = pblock.indexOf("\"names\"");
                    if (ai >= 0) {
                        int s = pblock.indexOf('[', ai);
                        int e2 = pblock.indexOf(']', ai);
                        if (s >= 0 && e2 > s) {
                            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(pblock.substring(s + 1, e2));
                            while (m.find()) {
                                names.add(m.group(1).replace("\\\"", "\"").replace("\\\\", "\\"));
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
            }
            final boolean fOnline = online;
            final int fCount = count;
            final int fMax = max;
            final List<String> fNames = names;
            SwingUtilities.invokeLater(() -> {
                serverStatusLoading = false;
                if (serverStatusLabel == null) {
                    return;
                }
                if (fOnline) {
                    serverStatusLabel.setText("Çevrimiçi - " + fCount + "/" + fMax + " oyuncu");
                    serverStatusLabel.setForeground(Color.WHITE);
                    if (serverDotLabel != null) {
                        serverDotLabel.setForeground(ACCENT);
                    }
                } else {
                    serverStatusLabel.setText("Sunucu şu an kapalı ya da bilgi alınamıyor");
                    serverStatusLabel.setForeground(new Color(158, 168, 184));
                    if (serverDotLabel != null) {
                        serverDotLabel.setForeground(ERROR);
                    }
                }
            });
        }, "Judycraft-ServerStatus");
        t.setDaemon(true);
        t.start();
    }

    private static int compareVersions(String a, String b) {
        String[] pa = a.trim().split("[^0-9]+");
        String[] pb = b.trim().split("[^0-9]+");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            int va = 0;
            int vb = 0;
            try {
                va = i < pa.length && !pa[i].isEmpty() ? Integer.parseInt(pa[i]) : 0;
            } catch (NumberFormatException ignored) {
            }
            try {
                vb = i < pb.length && !pb[i].isEmpty() ? Integer.parseInt(pb[i]) : 0;
            } catch (NumberFormatException ignored) {
            }
            if (va != vb) {
                return Integer.compare(va, vb);
            }
        }
        return 0;
    }

    private static void setUpdateStatus(String text) {
        SwingUtilities.invokeLater(() -> {
            if (updateStatusLabel != null) {
                updateStatusLabel.setText(text);
            }
        });
    }

    private static void checkForUpdates(boolean manual) {
        if (updateChecking) {
            return;
        }
        updateChecking = true;
        if (manual) {
            setUpdateStatus("Kontrol ediliyor...");
            setStatus("Güncelleme kontrol ediliyor...");
        }
        Thread thread = new Thread(() -> {
            try {
                HttpURLConnection connection = openConnection(UPDATE_INFO_URL, 4000, 5000);
                int code = connection.getResponseCode();
                if (code < 200 || code >= 300) {
                    throw new IOException("HTTP " + code);
                }
                String body;
                try (InputStream in = connection.getInputStream()) {
                    body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                }
                Properties info = new Properties();
                info.load(new StringReader(body));
                String remote = info.getProperty("version", "").trim();
                String jarUrl = info.getProperty("jar", "").trim();
                if (remote.isEmpty() || jarUrl.isEmpty()) {
                    throw new IOException("Sürüm bilgisi eksik");
                }
                boolean newer = compareVersions(remote, LAUNCHER_VERSION) > 0;
                SwingUtilities.invokeLater(() -> {
                    updateChecking = false;
                    updateAvailable = newer;
                    updateVersion = remote;
                    updateJarUrl = jarUrl;
                    if (newer) {
                        if (updateStatusLabel != null) {
                            updateStatusLabel.setText("Yeni sürüm hazır: " + remote + " (şu an: " + LAUNCHER_VERSION + ")");
                        }
                        if (updateNowButton != null) {
                            updateNowButton.setEnabled(true);
                        }
                        setStatus("Yeni launcher sürümü bulundu: " + remote + " — Ayarlar sekmesinden güncelle");
                    } else {
                        if (updateStatusLabel != null) {
                            updateStatusLabel.setText("Launcher güncel (sürüm " + LAUNCHER_VERSION + ")");
                        }
                        if (updateNowButton != null) {
                            updateNowButton.setEnabled(false);
                        }
                        if (manual) {
                            setStatus("Launcher güncel: " + LAUNCHER_VERSION);
                        }
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    updateChecking = false;
                    if (updateStatusLabel != null && (manual || updateStatusLabel.getText().startsWith("Güncelleme kontrol"))) {
                        updateStatusLabel.setText(manual ? "Güncelleme kontrol edilemedi." : "<html>Güncelleme kontrol edilemedi.<br>Çevrimdışı olabilirsin.</html>");
                    }
                    if (manual) {
                        setStatus("Güncelleme kontrol edilemedi");
                    }
                });
            }
        }, "judycraft-update-check");
        thread.setDaemon(true);
        thread.start();
    }

    private static void installUpdate() {
        if (!updateAvailable || updateJarUrl.isEmpty()) {
            return;
        }
        if (updateNowButton != null) {
            updateNowButton.setEnabled(false);
        }
        if (updateCheckButton != null) {
            updateCheckButton.setEnabled(false);
        }
        setUpdateStatus("Güncelleme indiriliyor...");
        Thread thread = new Thread(() -> {
            try {
                boolean packaged = Files.isRegularFile(appRoot.resolve("app").resolve("JudycraftLauncher.jar"));
                Path launcherDir = packaged ? appRoot.resolve("app") : appRoot.resolve("launcher");
                Files.createDirectories(launcherDir);
                Path newJar = launcherDir.resolve("JudycraftLauncher.jar.new");
                Path tmpJar = launcherDir.resolve("JudycraftLauncher.tmp");
                Files.deleteIfExists(tmpJar);
                downloadFile(updateJarUrl, tmpJar);
                if (tmpJar.toFile().length() < 10000) {
                    throw new IOException("İndirilen dosya geçersiz");
                }
                Files.move(tmpJar, newJar, StandardCopyOption.REPLACE_EXISTING);
                Path bat = launcherDir.resolve("update.bat");
                long pid = ProcessHandle.current().pid();
                String replaceLine = packaged
                    ? "move /y \"app\\JudycraftLauncher.jar.new\" \"app\\JudycraftLauncher.jar\" >NUL\r\n"
                    : "move /y \"launcher\\JudycraftLauncher.jar.new\" \"launcher\\JudycraftLauncher.jar\" >NUL\r\n";
                String restartLine = packaged
                    ? "start \"\" \"JudycraftLauncher.exe\"\r\n"
                    : "start \"\" \"Judycraft.bat\"\r\n";
                String script = "@echo off\r\n"
                    + "cd /d \"" + appRoot + "\"\r\n"
                    + ":wait\r\n"
                    + "tasklist /FI \"PID eq " + pid + "\" 2>NUL | find \"" + pid + "\" >NUL\r\n"
                    + "if not errorlevel 1 (\r\n"
                    + "  timeout /t 1 /nobreak >NUL\r\n"
                    + "  goto wait\r\n"
                    + ")\r\n"
                    + replaceLine
                    + restartLine
                    + "del \"%~f0\"\r\n";
                Files.writeString(bat, script, StandardCharsets.US_ASCII);
                SwingUtilities.invokeLater(() -> {
                    if (updateStatusLabel != null) {
                        updateStatusLabel.setText("Güncelleme hazır. Launcher yeniden başlatılıyor...");
                    }
                    try {
                        new ProcessBuilder("cmd.exe", "/c", "start", "\"\"", bat.toAbsolutePath().toString())
                            .directory(root.toFile())
                            .start();
                    } catch (IOException ex) {
                        setUpdateStatus("Güncelleme başlatılamadı: " + ex.getMessage());
                        if (updateNowButton != null) {
                            updateNowButton.setEnabled(true);
                        }
                        if (updateCheckButton != null) {
                            updateCheckButton.setEnabled(true);
                        }
                        return;
                    }
                    System.exit(0);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    setUpdateStatus("Güncelleme indirilemedi: " + ex.getMessage());
                    if (updateNowButton != null) {
                        updateNowButton.setEnabled(true);
                    }
                    if (updateCheckButton != null) {
                        updateCheckButton.setEnabled(true);
                    }
                });
            }
        }, "judycraft-update-install");
        thread.setDaemon(true);
        thread.start();
    }

    private static void showTab(String id) {
        if (contentLayout == null || contentPanel == null) {
            return;
        }
        activeTab = id;
        contentLayout.show(contentPanel, id);
        if (navPlay != null) {
            navPlay.setActive(id.equals("play"));
        }
        if (navProfile != null) {
            navProfile.setActive(id.equals("profile"));
        }
        if (navSkin != null) {
            navSkin.setActive(id.equals("skin"));
        }
        if (navMods != null) {
            navMods.setActive(id.equals("mods"));
        }
        if (navProfiles != null) {
            navProfiles.setActive(id.equals("profiles"));
        }
        if (navServers != null) {
            navServers.setActive(id.equals("servers"));
        }
        if (navSettings != null) {
            navSettings.setActive(id.equals("settings"));
        }
        if (id.equals("play")) {
            refreshPlayTab();
        } else if (id.equals("profile")) {
            refreshSkinUi();
            updateNameHint();
        } else if (id.equals("skin")) {
            ensureLibraryLoaded();
            ensureSkinStoreLoaded();
            updateSkinStoreStatus();
            if (skinStoreGrid != null) {
                skinStoreGrid.repaint();
            }
        } else if (id.equals("mods")) {
            scanMods();
        } else if (id.equals("profiles")) {
            if (profileListPanel != null) {
                profileListPanel.refresh();
            }
            refreshPlayTab();
        } else if (id.equals("servers")) {
            updateSpecialServerStateLabel();
        }
    }

    private static int countEnabledMods(Path modsDir) {
        if (modsDir == null || !Files.isDirectory(modsDir)) {
            return 0;
        }
        try (Stream<Path> stream = Files.list(modsDir)) {
            return (int) stream
                .filter(Files::isRegularFile)
                .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".jar"))
                .count();
        } catch (IOException e) {
            return 0;
        }
    }

    private static void refreshPlayTab() {
        Profile p = activeProfile();
        int mods = countEnabledMods(activeModsDir());
        if (playProfileNameLabel != null) {
            playProfileNameLabel.setText(p != null ? p.name : "-");
            playProfileMetaLabel.setText((fabricEnabled ? "Fabric 0.20.1" : "Vanilla") + "  •  " + mods + " mod");
        }
        if (playPlayerNameLabel != null) {
            playPlayerNameLabel.setText(currentUsername);
        }
        if (playPlayerSkinLabel != null) {
            boolean hasSkin = currentSkin != null && Files.isRegularFile(skinFile());
            playPlayerSkinLabel.setText((hasSkin ? "Skin: local.png" : "Skin: varsayılan") + "  •  " + (slimModel ? "İnce model" : "Geniş model"));
            playPlayerSkinLabel.setForeground(hasSkin ? ACCENT : TEXT_DIM);
        }
        if (playPreviewPanel != null) {
            playPreviewPanel.setSkin(currentSkin, slimModel);
        }
        if (editorNameLabel != null) {
            editorNameLabel.setText(currentUsername);
        }
        if (playRamSummary != null) {
            playRamSummary.setText("Bellek: " + ramLabel());
        }
        if (playResSummary != null) {
            boolean custom = resolutionToggle != null && resolutionToggle.isSelected();
            String w = widthField != null ? widthField.getText().trim() : props.getProperty("width", "1280");
            String h = heightField != null ? heightField.getText().trim() : props.getProperty("height", "720");
            playResSummary.setText(custom ? "Çözünürlük: " + w + " × " + h : "Çözünürlük: 1280 × 720");
        }
        if (playFabricSummary != null) {
            playFabricSummary.setText("Fabric: " + (fabricEnabled ? "Açık" : "Kapalı"));
            playFabricSummary.setForeground(fabricEnabled ? Color.WHITE : ERROR);
        }
    }

    private static void onNameChanged() {
        String raw = nameField.getText().trim();
        if (isValidName(raw)) {
            currentUsername = raw;
            summaryNameLabel.setText(raw);
            writeUsername(raw);
        } else {
            summaryNameLabel.setText(raw.isEmpty() ? "—" : raw);
        }
        updateNameHint();
        updateLaunchEnabled();
        refreshPlayTab();
    }

    private static void updateNameHint() {
        String raw = nameField != null ? nameField.getText().trim() : "";
        boolean valid = isValidName(raw);
        if (nameHint != null) {
            nameHint.setForeground(valid ? TEXT_DIM : ERROR);
            nameHint.setText(valid ? "3-16 karakter: harf, sayı veya _" : "Geçersiz ad: 3-16 karakter (harf, sayı, _)");
        }
    }

    private static void updateLaunchEnabled() {
        if (launchButton != null) {
            launchButton.setEnabled(!gameRunning && isValidName(currentUsername));
        }
    }

    private static void refreshSkinUi() {
        boolean hasSkin = currentSkin != null && Files.isRegularFile(skinFile());
        LibrarySkin activeLib = activeLibrarySkin();
        String skinName = activeLib != null ? activeLib.name + " (kitaplık)" : "local.png";
        if (summarySkinLabel != null) {
            summarySkinLabel.setText(hasSkin ? "Skin: " + skinName : "Skin: varsayılan");
            summarySkinLabel.setForeground(hasSkin ? ACCENT : TEXT_DIM);
        }
        if (skinStatusLabel != null) {
            if (hasSkin) {
                String size = currentSkin != null ? currentSkin.getWidth() + "x" + currentSkin.getHeight() : "?";
                skinStatusLabel.setText("Skin: " + skinName + " (" + size + ")");
            } else {
                skinStatusLabel.setText("Skin: yok (varsayılan görünüm)");
            }
        }
        if (modelButton != null) {
            modelButton.setText("Model: " + (slimModel ? "İnce (3px)" : "Geniş (4px)"));
        }
        if (previewPanel != null) {
            previewPanel.setSkin(currentSkin, slimModel);
        }
        if (summaryHead != null) {
            summaryHead.setSkin(currentSkin);
        }
        refreshPlayTab();
    }

    private static void toggleModel() {
        slimModel = !slimModel;
        writeModel();
        refreshSkinUi();
        if (statusLabel != null) {
            statusLabel.setText("Model kaydedildi: " + (slimModel ? "İnce (3px)" : "Geniş (4px)"));
        }
        if (Files.isRegularFile(skinFile())) {
            syncSkinToServer(false);
        }
    }

    private static void chooseSkin() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Skin PNG seç");
        chooser.setFileFilter(new FileNameExtensionFilter("Minecraft skini (*.png)", "png"));
        String lastDir = props.getProperty("skinDir", "");
        if (!lastDir.isEmpty()) {
            File dir = new File(lastDir);
            if (dir.isDirectory()) {
                chooser.setCurrentDirectory(dir);
            }
        }
        int result = chooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            File chosen = chooser.getSelectedFile();
            props.setProperty("skinDir", chosen.getParent());
            importSkin(chosen.toPath());
        }
    }

    private static void importSkin(Path source) {
        try {
            if (!Files.isRegularFile(source)) {
                JOptionPane.showMessageDialog(frame, "Dosya bulunamadı: " + source, "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            BufferedImage image = ImageIO.read(source.toFile());
            if (image == null || image.getWidth() != 64 || (image.getHeight() != 64 && image.getHeight() != 32)) {
                JOptionPane.showMessageDialog(frame, "Geçersiz skin. PNG 64x64 veya 64x32 olmalı.", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Path target = skinFile();
            Files.createDirectories(target.getParent());
            if (!source.toAbsolutePath().normalize().equals(target.toAbsolutePath().normalize())) {
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            }
            BufferedImage copied = ImageIO.read(target.toFile());
            currentSkin = copied != null ? copied : image;
            props.remove(ACTIVE_LIBRARY_SKIN_KEY);
            refreshSkinUi();
            saveProps();
            statusLabel.setText("Skin yüklendi: " + image.getWidth() + "x" + image.getHeight());
            syncSkinToServer(false);
        } catch (Throwable t) {
            JOptionPane.showMessageDialog(frame, "Skin yüklenemedi: " + t.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void removeSkin() {
        try {
            Files.deleteIfExists(skinFile());
        } catch (IOException ignored) {
        }
        currentSkin = loadSkinImage();
        props.remove(ACTIVE_LIBRARY_SKIN_KEY);
        saveProps();
        refreshSkinUi();
        statusLabel.setText("Skin kaldırıldı (varsayılan görünüm)");
        syncSkinToServer(true);
    }

    private static String postSkinJson(String path, String payload) {
        String base = apiBaseUrl();
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        if (base.isEmpty()) {
            return "";
        }
        try {
            HttpURLConnection c = openConnection(base + path, 2500, 5000);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            c.setRequestProperty("Accept", "application/json");
            try (OutputStream out = c.getOutputStream()) {
                out.write(payload.getBytes(StandardCharsets.UTF_8));
            }
            int code = c.getResponseCode();
            InputStream in = code >= 200 && code < 300 ? c.getInputStream() : c.getErrorStream();
            if (in == null) {
                return "";
            }
            try (InputStream stream = in) {
                return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            return "";
        }
    }

    private static String uploadSkinSet() {
        Path f = skinFile();
        if (!Files.isRegularFile(f)) {
            return "";
        }
        try {
            String image = Base64.getEncoder().encodeToString(Files.readAllBytes(f));
            String payload = "{\"username\":\"" + LoginOverlay.jsonEscape(currentUsername)
                    + "\",\"model\":\"" + (slimModel ? "slim" : "wide")
                    + "\",\"image\":\"" + image + "\"}";
            String body = postSkinJson("/api/skin/upload", payload);
            if (body.isEmpty()) {
                return "";
            }
            if (body.contains("\"ok\": true") || body.contains("\"ok\":true")) {
                return "Skin sunucuya kaydedildi.";
            }
            String message = extractJsonString(body, "message");
            return message != null ? message : "";
        } catch (Throwable t) {
            return "";
        }
    }

    private static String uploadSkinDelete() {
        String payload = "{\"username\":\"" + LoginOverlay.jsonEscape(currentUsername) + "\"}";
        String body = postSkinJson("/api/skin/delete", payload);
        if (body.isEmpty()) {
            return "";
        }
        if (body.contains("\"ok\": true") || body.contains("\"ok\":true")) {
            return "Skin sunucudan kaldırıldı.";
        }
        String message = extractJsonString(body, "message");
        return message != null ? message : "";
    }

    private static void syncSkinToServer(boolean delete) {
        Thread t = new Thread(() -> {
            String message = delete ? uploadSkinDelete() : uploadSkinSet();
            if (message == null || message.isEmpty()) {
                return;
            }
            SwingUtilities.invokeLater(() -> {
                if (skinStatusLabel != null) {
                    skinStatusLabel.setText(message);
                }
                if (statusLabel != null) {
                    statusLabel.setText(message);
                }
            });
        }, "Judycraft-SkinUpload");
        t.setDaemon(true);
        t.start();
    }

    // ===== SKIN KUTUPHANESI =====
    private static void ensureLibraryLoaded() {
        if (libraryLoaded) {
            return;
        }
        libraryLoaded = true;
        librarySkins = new ArrayList<>();
        Path index = skinLibraryIndex();
        if (!Files.isRegularFile(index)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(index, StandardCharsets.UTF_8)) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split("\t", -1);
                String id = parts[0].trim();
                if (id.isEmpty()) {
                    continue;
                }
                Path file = skinLibraryDir().resolve(id + ".png");
                if (!Files.isRegularFile(file)) {
                    continue;
                }
                String fallbackName = "Skin " + id.substring(0, Math.min(8, id.length()));
                String name = parts.length > 1 && !parts[1].isBlank() ? parts[1] : fallbackName;
                String variant = parts.length > 2 && !parts[2].isBlank() ? parts[2] : "classic";
                BufferedImage image = null;
                try {
                    image = ImageIO.read(file.toFile());
                } catch (IOException ignored) {
                }
                if (image == null) {
                    continue;
                }
                librarySkins.add(new LibrarySkin(id, name, variant, image));
            }
        } catch (IOException ignored) {
        }
    }

    private static void saveLibraryIndex() {
        try {
            Files.createDirectories(skinLibraryIndex().getParent());
            StringBuilder sb = new StringBuilder();
            for (LibrarySkin skin : librarySkins) {
                String clean = skin.name.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
                sb.append(skin.id).append('\t').append(clean).append('\t').append(skin.variant).append('\n');
            }
            Files.writeString(skinLibraryIndex(), sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    private static LibrarySkin findLibrarySkin(String id) {
        ensureLibraryLoaded();
        for (LibrarySkin skin : librarySkins) {
            if (skin.id.equals(id)) {
                return skin;
            }
        }
        return null;
    }

    private static void addLibrarySkin(LibrarySkin entry) {
        ensureLibraryLoaded();
        librarySkins.removeIf(skin -> skin.id.equals(entry.id));
        librarySkins.add(0, entry);
        saveLibraryIndex();
    }

    private static void removeLibrarySkin(LibrarySkin entry) {
        ensureLibraryLoaded();
        boolean wasActive = isActiveLibrarySkin(entry.id);
        try {
            Files.deleteIfExists(skinLibraryDir().resolve(entry.id + ".png"));
        } catch (IOException ignored) {
        }
        librarySkins.removeIf(skin -> skin.id.equals(entry.id));
        saveLibraryIndex();
        if (wasActive) {
            try {
                Files.deleteIfExists(skinFile());
            } catch (IOException ignored) {
            }
            props.remove(ACTIVE_LIBRARY_SKIN_KEY);
            saveProps();
            currentSkin = loadSkinImage();
            refreshSkinUi();
        }
        if (statusLabel != null) {
            statusLabel.setText("Skin kütüphaneden silindi: " + entry.name);
        }
    }

    private static boolean isActiveLibrarySkin(String id) {
        return id != null && !id.isEmpty() && id.equals(props.getProperty(ACTIVE_LIBRARY_SKIN_KEY, "")) && Files.isRegularFile(skinFile());
    }

    private static LibrarySkin activeLibrarySkin() {
        String id = props.getProperty(ACTIVE_LIBRARY_SKIN_KEY, "");
        if (id.isEmpty() || !Files.isRegularFile(skinFile())) {
            return null;
        }
        return findLibrarySkin(id);
    }

    private static void applyLibrarySkin(LibrarySkin entry) {
        try {
            ensureLibraryLoaded();
            Path source = skinLibraryDir().resolve(entry.id + ".png");
            if (!Files.isRegularFile(source)) {
                if (statusLabel != null) {
                    statusLabel.setText("Skin dosyası bulunamadı: " + entry.name);
                }
                return;
            }
            Path target = skinFile();
            Files.createDirectories(target.getParent());
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            BufferedImage image = ImageIO.read(target.toFile());
            currentSkin = image != null ? image : entry.image;
            slimModel = "slim".equalsIgnoreCase(entry.variant);
            writeModel();
            props.setProperty(ACTIVE_LIBRARY_SKIN_KEY, entry.id);
            refreshSkinUi();
            saveProps();
            if (statusLabel != null) {
                statusLabel.setText("Skin uygulandı: " + entry.name);
            }
            syncSkinToServer(false);
        } catch (Throwable t) {
            if (statusLabel != null) {
                statusLabel.setText("Skin uygulanamadı: " + t.getMessage());
            }
        }
    }

    private static void openSkinLibrary() {
        if (frame == null) {
            return;
        }
        ensureLibraryLoaded();
        SkinLibraryDialog dialog = new SkinLibraryDialog(frame);
        dialog.setVisible(true);
        refreshSkinUi();
        if (skinStoreGrid != null) {
            skinStoreGrid.repaint();
        }
        updateSkinStoreStatus();
    }

    // ===== SKIN GALERISI (MINESKIN) =====
    private static void ensureSkinStoreLoaded() {
        if (!storeLoadedOnce && !storeLoading) {
            loadSkinStore(false);
        }
    }

    private static void updateSkinStoreButtons() {
        boolean loading = storeLoading;
        if (skinRefreshButton != null) {
            skinRefreshButton.setEnabled(!loading);
        }
        if (skinMoreButton != null) {
            skinMoreButton.setEnabled(!loading && !storeNextCursor.isEmpty());
        }
    }

    private static void updateSkinStoreStatus() {
        if (skinStoreStatus == null) {
            return;
        }
        if (storeLoading) {
            if (!storeLoadingAppend) {
                skinStoreStatus.setText(storeQuery.isEmpty() ? "Önerilen skinler yükleniyor..." : "\"" + storeQuery + "\" aranıyor...");
            } else {
                skinStoreStatus.setText(storeQuery.isEmpty() ? "Daha fazla skin yükleniyor..." : "\"" + storeQuery + "\" için daha fazla sonuç yükleniyor...");
            }
            return;
        }
        if (storeSkins.isEmpty()) {
            if (!storeLoadedOnce) {
                skinStoreStatus.setText(" ");
            } else if (storeQuery.isEmpty()) {
                skinStoreStatus.setText("Skin bulunamadı. Yenile'ye bas.");
            } else {
                skinStoreStatus.setText("\"" + storeQuery + "\" için sonuç bulunamadı. Başka bir kelime dene.");
            }
            return;
        }
        ensureLibraryLoaded();
        int inLibrary = 0;
        for (StoreSkin item : storeSkins) {
            if (findLibrarySkin(item.id) != null) {
                inLibrary++;
            }
        }
        String prefix = storeQuery.isEmpty() ? storeSkins.size() + " skin gösteriliyor" : "\"" + storeQuery + "\" için " + storeSkins.size() + " sonuç";
        skinStoreStatus.setText(prefix + " • " + inLibrary + " tanesi kütüphanede • tıkla ve indir");
    }

    private static String displayStoreName(StoreSkin item) {
        if (item.name != null && !item.name.isBlank()) {
            return item.name;
        }
        String shortId = item.shortId.isEmpty() ? item.id.substring(0, Math.min(8, item.id.length())) : item.shortId;
        return "Skin " + shortId;
    }

    private static void loadSkinStore(boolean append) {
        if (storeLoading) {
            return;
        }
        String query = skinSearchField != null ? skinSearchField.getText().trim() : "";
        if (!append) {
            storeQuery = query;
            storeNextCursor = "";
        }
        final String after = append ? storeNextCursor : "";
        if (append && after.isEmpty()) {
            return;
        }
        final String activeQuery = storeQuery;
        storeLoading = true;
        storeLoadingAppend = append;
        updateSkinStoreButtons();
        updateSkinStoreStatus();
        new Thread(() -> {
            try {
                StringBuilder urlBuilder = new StringBuilder(MINESKIN_API).append("/skins?size=24");
                if (!activeQuery.isEmpty()) {
                    urlBuilder.append("&filter=").append(URLEncoder.encode(activeQuery, StandardCharsets.UTF_8).replace("+", "%20"));
                }
                if (!after.isEmpty()) {
                    urlBuilder.append("&after=").append(URLEncoder.encode(after, StandardCharsets.UTF_8));
                }
                String url = urlBuilder.toString();
                Map<String, Object> root = asMap(MiniJson.parse(httpGet(url)));
                List<StoreSkin> found = new ArrayList<>();
                String next = "";
                if (root != null) {
                    for (Object o : asList(root.get("skins"))) {
                        Map<String, Object> s = asMap(o);
                        if (s == null) {
                            continue;
                        }
                        String uuid = str(s, "uuid", "");
                        String texture = str(s, "texture", "");
                        if (uuid.isEmpty() || texture.isEmpty()) {
                            continue;
                        }
                        found.add(new StoreSkin(uuid, str(s, "shortId", ""), str(s, "name", ""), texture));
                    }
                    Map<String, Object> pagination = asMap(root.get("pagination"));
                    Map<String, Object> nextPage = pagination == null ? null : asMap(pagination.get("next"));
                    next = nextPage == null ? "" : str(nextPage, "after", "");
                }
                final String nextCursor = next;
                SwingUtilities.invokeLater(() -> {
                    if (append) {
                        Set<String> known = new HashSet<>();
                        for (StoreSkin s : storeSkins) {
                            known.add(s.id);
                        }
                        for (StoreSkin s : found) {
                            if (known.add(s.id)) {
                                storeSkins.add(s);
                            }
                        }
                    } else {
                        storeSkins = found;
                        if (skinStoreScroll != null) {
                            skinStoreScroll.getViewport().setViewPosition(new Point(0, 0));
                        }
                    }
                    storeNextCursor = nextCursor;
                    storeLoading = false;
                    storeLoadedOnce = true;
                    if (skinStoreGrid != null) {
                        skinStoreGrid.updateItems();
                    }
                    updateSkinStoreButtons();
                    updateSkinStoreStatus();
                    requestStoreImages();
                });
            } catch (Throwable ex) {
                SwingUtilities.invokeLater(() -> {
                    storeLoading = false;
                    storeLoadedOnce = true;
                    updateSkinStoreButtons();
                    if (skinStoreStatus != null) {
                        skinStoreStatus.setText("Skinler yüklenemedi: " + ex.getMessage() + " • Yenile ile tekrar dene");
                    }
                });
            }
        }, "Judycraft-SkinStore").start();
    }

    private static void requestStoreImages() {
        for (StoreSkin item : storeSkins) {
            final String texture = item.texture;
            if (STORE_SKIN_IMAGES.containsKey(texture) || STORE_SKIN_IMAGE_FAILED.contains(texture) || !STORE_SKIN_IMAGE_PENDING.add(texture)) {
                continue;
            }
            SKIN_IMAGE_POOL.execute(() -> {
                try {
                    BufferedImage img = fetchImage(MINESKIN_TEXTURE_URL + texture);
                    if (img != null) {
                        if (STORE_SKIN_IMAGES.size() > 400) {
                            STORE_SKIN_IMAGES.clear();
                        }
                        STORE_SKIN_IMAGES.put(texture, img);
                        SwingUtilities.invokeLater(() -> {
                            if (skinStoreGrid != null) {
                                skinStoreGrid.repaint();
                            }
                        });
                    } else {
                        STORE_SKIN_IMAGE_FAILED.add(texture);
                    }
                } catch (Throwable ex) {
                    STORE_SKIN_IMAGE_FAILED.add(texture);
                } finally {
                    STORE_SKIN_IMAGE_PENDING.remove(texture);
                }
            });
        }
    }

    private static void handleStoreCardClick(StoreSkin item) {
        if (item == null || item.downloading) {
            return;
        }
        ensureLibraryLoaded();
        LibrarySkin lib = findLibrarySkin(item.id);
        if (lib != null) {
            if (isActiveLibrarySkin(lib.id)) {
                if (statusLabel != null) {
                    statusLabel.setText("Bu skin zaten kullanılıyor: " + lib.name);
                }
                return;
            }
            applyLibrarySkin(lib);
            if (skinStoreGrid != null) {
                skinStoreGrid.repaint();
            }
            updateSkinStoreStatus();
            return;
        }
        downloadStoreSkin(item);
    }

    private static void downloadStoreSkin(StoreSkin item) {
        item.downloading = true;
        if (skinStoreGrid != null) {
            skinStoreGrid.repaint();
        }
        if (statusLabel != null) {
            statusLabel.setText("Skin indiriliyor: " + displayStoreName(item));
        }
        new Thread(() -> {
            try {
                String variant = "classic";
                String skinUrl = MINESKIN_TEXTURE_URL + item.texture;
                try {
                    Map<String, Object> detailRoot = asMap(MiniJson.parse(httpGet(MINESKIN_API + "/skins/" + URLEncoder.encode(item.id, StandardCharsets.UTF_8))));
                    Map<String, Object> skinObj = detailRoot == null ? null : asMap(detailRoot.get("skin"));
                    if (skinObj != null) {
                        String v = str(skinObj, "variant", "");
                        if (!v.isEmpty()) {
                            variant = v;
                        }
                        Map<String, Object> texture = asMap(skinObj.get("texture"));
                        Map<String, Object> urlObj = texture == null ? null : asMap(texture.get("url"));
                        String u = urlObj == null ? "" : str(urlObj, "skin", "");
                        if (u.startsWith("http")) {
                            skinUrl = u;
                        }
                    }
                } catch (Throwable ignored) {
                }
                Path dir = skinLibraryDir();
                Files.createDirectories(dir);
                Path target = dir.resolve(item.id + ".png");
                downloadFile(skinUrl, target);
                BufferedImage image = ImageIO.read(target.toFile());
                if (image == null || image.getWidth() != 64 || (image.getHeight() != 64 && image.getHeight() != 32)) {
                    Files.deleteIfExists(target);
                    throw new IOException("Geçersiz skin dosyası");
                }
                final String displayName = displayStoreName(item);
                final String finalVariant = variant;
                SwingUtilities.invokeLater(() -> {
                    item.downloading = false;
                    addLibrarySkin(new LibrarySkin(item.id, displayName, finalVariant, image));
                    if (skinStoreGrid != null) {
                        skinStoreGrid.repaint();
                    }
                    updateSkinStoreStatus();
                    if (statusLabel != null) {
                        statusLabel.setText("Kütüphaneye eklendi: " + displayName + " • tekrar tıkla ve kullan");
                    }
                });
            } catch (Throwable ex) {
                SwingUtilities.invokeLater(() -> {
                    item.downloading = false;
                    if (skinStoreGrid != null) {
                        skinStoreGrid.repaint();
                    }
                    if (statusLabel != null) {
                        statusLabel.setText("Skin indirilemedi: " + ex.getMessage());
                    }
                });
            }
        }, "Judycraft-SkinDownload").start();
    }

    private static String fitText(FontMetrics fm, String text, int maxWidth) {
        if (text == null) {
            return "";
        }
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        int end = text.length();
        while (end > 0 && fm.stringWidth(text.substring(0, end) + "...") > maxWidth) {
            end--;
        }
        return text.substring(0, end) + "...";
    }

    private static void paintSkinCard(Graphics2D g2, int x, int y, int cardW, int cardH, BufferedImage skin, boolean slim, String name, String footer, Color footerBg, Color footerFg, boolean hovered) {
        g2.setColor(hovered ? new Color(32, 42, 58, 238) : new Color(22, 28, 40, 220));
        g2.fillRoundRect(x, y, cardW, cardH, 12, 12);
        g2.setColor(hovered ? new Color(104, 170, 224, 180) : new Color(255, 255, 255, 28));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, cardW - 1, cardH - 1, 12, 12);

        int pw = 48;
        int ph = 96;
        int px = x + (cardW - pw) / 2;
        int py = y + 6;
        if (skin != null) {
            BufferedImage body = PlayerPreviewPanel.buildFrontView(skin, slim);
            if (body != null) {
                Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g2.drawImage(body, px, py, pw, ph, null);
                if (oldInterp != null) {
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
                }
            }
        } else {
            g2.setColor(new Color(255, 255, 255, 16));
            g2.fillRoundRect(px + 4, py + 8, pw - 8, ph - 16, 8, 8);
            g2.setColor(new Color(140, 150, 166));
            g2.setFont(uiFont(Font.PLAIN, 10));
            FontMetrics fmWait = g2.getFontMetrics();
            String waitText = "yükleniyor";
            g2.drawString(waitText, px + (pw - fmWait.stringWidth(waitText)) / 2, py + ph / 2);
        }

        g2.setFont(uiFont(Font.BOLD, 11));
        FontMetrics fmName = g2.getFontMetrics();
        String shownName = fitText(fmName, name, cardW - 14);
        g2.setColor(new Color(232, 238, 246));
        g2.drawString(shownName, x + (cardW - fmName.stringWidth(shownName)) / 2, y + 118);

        int fw = cardW - 24;
        int fh = 24;
        int fx = x + 12;
        int fy = y + cardH - 8 - fh;
        g2.setColor(footerBg);
        g2.fillRoundRect(fx, fy, fw, fh, 8, 8);
        g2.setColor(new Color(255, 255, 255, 26));
        g2.drawRoundRect(fx, fy, fw - 1, fh - 1, 8, 8);
        g2.setFont(uiFont(Font.BOLD, 11));
        FontMetrics fmFooter = g2.getFontMetrics();
        g2.setColor(footerFg);
        g2.drawString(footer, fx + (fw - fmFooter.stringWidth(footer)) / 2, fy + (fh - fmFooter.getHeight()) / 2 + fmFooter.getAscent());
    }

    private static void openModsFolder() {
        try {
            Path modsDir = activeModsDir();
            Files.createDirectories(modsDir);
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(modsDir.toFile());
            } else {
                JOptionPane.showMessageDialog(frame, "Mod klasörü: " + modsDir, "Modlar", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Throwable t) {
            JOptionPane.showMessageDialog(frame, "Klasör açılamadı: " + activeModsDir(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void updateModsInfo() {
        if (modsInfoLabel == null) {
            return;
        }
        int enabledCount = 0;
        for (ModEntry entry : modEntries) {
            if (entry.enabled) {
                enabledCount++;
            }
        }
        String prefix = fabricEnabled ? "Fabric 0.20.1" : "Fabric kapalı";
        modsInfoLabel.setText(prefix + " • " + enabledCount + " mod");
        modsInfoLabel.setForeground(fabricEnabled ? TEXT_DIM : ERROR);
    }

    private static void scanMods() {
        Path modsDir = activeModsDir();
        List<ModEntry> list = new ArrayList<>();
        try {
            Files.createDirectories(modsDir);
            try (Stream<Path> stream = Files.list(modsDir)) {
                List<Path> files = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String n = p.getFileName().toString().toLowerCase();
                        return n.endsWith(".jar") || n.endsWith(".jar.disabled");
                    })
                    .sorted(Comparator.comparing(p -> p.getFileName().toString().toLowerCase()))
                    .toList();
                for (Path file : files) {
                    String fileName = file.getFileName().toString();
                    boolean enabled = !fileName.toLowerCase().endsWith(".disabled");
                    String baseName = fileName;
                    if (baseName.toLowerCase().endsWith(".disabled")) {
                        baseName = baseName.substring(0, baseName.length() - ".disabled".length());
                    }
                    String[] meta = readModMeta(file);
                    String displayName = meta != null && !meta[0].isEmpty() ? meta[0] : baseName;
                    String version = meta != null ? meta[1] : "";
                    list.add(new ModEntry(file, fileName, displayName, version, enabled));
                }
            }
        } catch (IOException ignored) {
        }
        list.sort(Comparator.comparing((ModEntry e) -> !e.enabled).thenComparing(e -> e.displayName.toLowerCase()));
        modEntries = list;
        if (modListPanel != null) {
            modListPanel.updateEntries(modEntries);
        }
        updateModsInfo();
        refreshPlayTab();
        if (profileListPanel != null) {
            profileListPanel.refresh();
        }
    }

    private static String[] readModMeta(Path file) {
        try (ZipFile zip = new ZipFile(file.toFile())) {
            ZipEntry entry = zip.getEntry("fabric.mod.json");
            if (entry != null) {
                try (InputStream in = zip.getInputStream(entry)) {
                    String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    return new String[]{extractJsonString(json, "name"), extractJsonString(json, "version")};
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static String extractJsonString(String json, String key) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        if (m.find()) {
            return m.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
        }
        return "";
    }

    private static void toggleMod(int row) {
        if (row < 0 || row >= modEntries.size()) {
            return;
        }
        ModEntry entry = modEntries.get(row);
        Path source = entry.file;
        Path target;
        if (entry.enabled) {
            target = source.resolveSibling(entry.fileName + ".disabled");
        } else {
            String name = entry.fileName;
            if (name.toLowerCase().endsWith(".disabled")) {
                name = name.substring(0, name.length() - ".disabled".length());
            }
            target = source.resolveSibling(name);
        }
        try {
            Files.move(source, target);
            scanMods();
            statusLabel.setText("Mod " + (entry.enabled ? "kapatıldı: " : "açıldı: ") + entry.displayName);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Mod değiştirilemedi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void setStatus(String text) {
        SwingUtilities.invokeLater(() -> {
            if (statusLabel != null) {
                statusLabel.setText(text);
            }
        });
    }

    private static void openModBrowser() {
        if (frame == null) {
            return;
        }
        ModBrowserDialog dialog = new ModBrowserDialog(frame);
        dialog.setVisible(true);
        scanMods();
    }

    private static String sha1(Path file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) {
                md.update(buffer, 0, read);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : md.digest()) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static String httpPostJson(String url, String body) throws IOException {
        HttpURLConnection connection = openConnection(url);
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        try (OutputStream out = connection.getOutputStream()) {
            out.write(body.getBytes(StandardCharsets.UTF_8));
        }
        int code = connection.getResponseCode();
        if (code < 200 || code >= 300) {
            throw new IOException("HTTP " + code);
        }
        try (InputStream in = connection.getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object value) {
        return value instanceof Map ? (Map<String, Object>) value : null;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> asList(Object value) {
        return value instanceof List ? (List<Object>) value : List.of();
    }

    private static String str(Map<String, Object> map, String key, String fallback) {
        if (map == null) {
            return fallback;
        }
        Object value = map.get(key);
        return value == null ? fallback : String.valueOf(value);
    }

    private static long num(Map<String, Object> map, String key) {
        if (map == null) {
            return 0L;
        }
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }

    private static String fileSha1(Map<String, Object> file) {
        Map<String, Object> hashes = asMap(file.get("hashes"));
        return hashes == null ? "" : str(hashes, "sha1", "");
    }

    private static Map<String, Object> primaryFile(Map<String, Object> version) {
        Map<String, Object> first = null;
        for (Object o : asList(version.get("files"))) {
            Map<String, Object> file = asMap(o);
            if (file == null) {
                continue;
            }
            if (first == null) {
                first = file;
            }
            if (Boolean.TRUE.equals(file.get("primary"))) {
                return file;
            }
        }
        return first;
    }

    private static Map<String, Object> pickVersionForProject(String projectId) throws IOException {
        String url = MODRINTH_API + "/project/" + URLEncoder.encode(projectId, StandardCharsets.UTF_8).replace("+", "%20")
            + "/version?loaders=%5B%22fabric%22%5D&game_versions=%5B%2226.1%22%5D";
        List<Object> versions = asList(MiniJson.parse(httpGet(url)));
        Map<String, Object> best = null;
        for (Object o : versions) {
            Map<String, Object> version = asMap(o);
            if (version == null || primaryFile(version) == null) {
                continue;
            }
            if ("release".equals(str(version, "version_type", ""))) {
                return version;
            }
            if (best == null) {
                best = version;
            }
        }
        if (best == null) {
            throw new IOException("26.1 + Fabric için uyumlu sürüm bulunamadı");
        }
        return best;
    }

    private static Map<String, Path> installedProjectFiles() {
        return installedProjectFiles(false);
    }

    private static Map<String, Path> installedProjectFiles(boolean includeDisabled) {
        Map<String, Path> result = new LinkedHashMap<>();
        try {
            Path modsDir = activeModsDir();
            Files.createDirectories(modsDir);
            List<Path> files;
            try (Stream<Path> stream = Files.list(modsDir)) {
                files = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
                        return n.endsWith(".jar") || (includeDisabled && n.endsWith(".jar.disabled"));
                    })
                    .sorted()
                    .toList();
            }
            if (files.isEmpty()) {
                return result;
            }
            Map<String, Path> hashToPath = new LinkedHashMap<>();
            for (Path file : files) {
                try {
                    hashToPath.put(sha1(file), file);
                } catch (Exception ignored) {
                }
            }
            if (hashToPath.isEmpty()) {
                return result;
            }
            StringBuilder hashes = new StringBuilder("[");
            boolean first = true;
            for (String hash : hashToPath.keySet()) {
                if (!first) {
                    hashes.append(',');
                }
                hashes.append('"').append(hash).append('"');
                first = false;
            }
            hashes.append(']');
            String response = httpPostJson(MODRINTH_API + "/version_files", "{\"hashes\":" + hashes + ",\"algorithm\":\"sha1\"}");
            Map<String, Object> map = asMap(MiniJson.parse(response));
            if (map != null) {
                for (Map.Entry<String, Object> entry : map.entrySet()) {
                    Map<String, Object> version = asMap(entry.getValue());
                    Path file = hashToPath.get(entry.getKey());
                    if (version != null && file != null) {
                        String projectId = str(version, "project_id", "");
                        if (!projectId.isEmpty()) {
                            result.put(projectId, file);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    private static int installProject(String projectId, Set<String> projects, Map<String, Path> projectFiles, int depth, Consumer<String> progress) throws IOException {
        if (projectId == null || projectId.isEmpty() || depth > 4 || !projects.add(projectId)) {
            return 0;
        }
        progress.accept("Sürüm seçiliyor...");
        Map<String, Object> version = pickVersionForProject(projectId);
        Map<String, Object> file = primaryFile(version);
        String fileName = str(file, "filename", "");
        String url = str(file, "url", "");
        if (fileName.isEmpty() || url.isEmpty() || fileName.contains("/") || fileName.contains("\\")) {
            throw new IOException("Geçersiz dosya bilgisi");
        }
        progress.accept("İndiriliyor: " + fileName);
        Path modsDir = activeModsDir();
        Files.createDirectories(modsDir);
        Path target = modsDir.resolve(fileName);
        Path part = modsDir.resolve(fileName + ".part");
        downloadFile(url, part);
        Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
        Path old = projectFiles.get(projectId);
        if (old != null && !old.toAbsolutePath().normalize().equals(target.toAbsolutePath().normalize())) {
            Files.deleteIfExists(old);
        }
        projectFiles.put(projectId, target);
        int count = 1;
        List<String> optionalCandidates = new ArrayList<>();
        List<String> embeddedCandidates = new ArrayList<>();
        for (Object o : asList(version.get("dependencies"))) {
            Map<String, Object> dep = asMap(o);
            if (dep == null) {
                continue;
            }
            String depType = str(dep, "dependency_type", "");
            String depProject = str(dep, "project_id", "");
            String depVersion = str(dep, "version_id", "");
            if ("incompatible".equals(depType)) {
                continue;
            }
            if (!"required".equals(depType)) {
                if (!depProject.isEmpty()) {
                    if ("optional".equals(depType)) {
                        optionalCandidates.add(depProject);
                    } else if ("embedded".equals(depType)) {
                        embeddedCandidates.add(depProject);
                    }
                }
                continue;
            }
            if (!depProject.isEmpty()) {
                count += installProject(depProject, projects, projectFiles, depth + 1, progress);
            } else if (!depVersion.isEmpty()) {
                try {
                    Map<String, Object> dv = asMap(MiniJson.parse(httpGet(MODRINTH_API + "/version/" + URLEncoder.encode(depVersion, StandardCharsets.UTF_8).replace("+", "%20"))));
                    if (dv != null) {
                        String p = str(dv, "project_id", "");
                        if (!p.isEmpty()) {
                            count += installProject(p, projects, projectFiles, depth + 1, progress);
                        }
                    }
                } catch (IOException ignored) {
                }
            }
        }
        List<String> resolveCandidates = new ArrayList<>(optionalCandidates);
        resolveCandidates.addAll(embeddedCandidates);
        count += resolveMissingModDependencies(target, resolveCandidates, projects, projectFiles, depth, progress);
        return count;
    }

    private static int resolveMissingModDependencies(Path modJar, List<String> candidateProjects, Set<String> projects, Map<String, Path> projectFiles, int depth, Consumer<String> progress) throws IOException {
        Set<String> missing = new HashSet<>(requiredModIds(modJar));
        missing.removeAll(installedModIds());
        if (missing.isEmpty()) {
            return 0;
        }
        int count = 0;
        Set<String> checked = new HashSet<>();
        int guard = 0;
        while (!missing.isEmpty() && guard++ < 8) {
            boolean installedOne = false;
            for (String candidate : candidateProjects) {
                if (candidate == null || candidate.isEmpty() || projects.contains(candidate) || !checked.add(candidate)) {
                    continue;
                }
                try {
                    progress.accept("Bağımlılık kontrol ediliyor...");
                    Map<String, Object> version = pickVersionForProject(candidate);
                    Map<String, Object> file = primaryFile(version);
                    if (file == null) {
                        continue;
                    }
                    String url = str(file, "url", "");
                    if (url.isEmpty()) {
                        continue;
                    }
                    Path tmpDir = runDir.resolve(".launcher");
                    Files.createDirectories(tmpDir);
                    Path tmp = tmpDir.resolve("dep-check-" + candidate + ".jar");
                    downloadFile(url, tmp);
                    Set<String> ids = new HashSet<>();
                    collectModIds(tmp, ids, 0);
                    Files.deleteIfExists(tmp);
                    if (ids.stream().anyMatch(missing::contains)) {
                        count += installProject(candidate, projects, projectFiles, depth + 1, progress);
                        installedOne = true;
                        break;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (!installedOne) {
                break;
            }
            missing = new HashSet<>(requiredModIds(modJar));
            missing.removeAll(installedModIds());
        }
        return count;
    }

    private static Set<String> installedModIds() {
        Set<String> ids = new HashSet<>();
        Path modsDir = activeModsDir();
        if (!Files.isDirectory(modsDir)) {
            return ids;
        }
        try (Stream<Path> stream = Files.list(modsDir)) {
            List<Path> jars = stream
                .filter(Files::isRegularFile)
                .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".jar"))
                .toList();
            for (Path jar : jars) {
                collectModIds(jar, ids, 0);
            }
        } catch (IOException ignored) {
        }
        return ids;
    }

    private static void collectModIds(Path jarFile, Set<String> ids, int depth) {
        if (depth > 2) {
            return;
        }
        try (ZipFile zip = new ZipFile(jarFile.toFile())) {
            ZipEntry entry = zip.getEntry("fabric.mod.json");
            if (entry != null) {
                try (InputStream in = zip.getInputStream(entry)) {
                    String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    String id = extractJsonString(json, "id");
                    if (!id.isEmpty()) {
                        ids.add(id);
                    }
                    Matcher provides = Pattern.compile("\"provides\"\\s*:\\s*\\[([^\\]]*)\\]").matcher(json);
                    if (provides.find()) {
                        Matcher item = Pattern.compile("\"([^\"]+)\"").matcher(provides.group(1));
                        while (item.find()) {
                            ids.add(item.group(1));
                        }
                    }
                }
            }
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry nested = entries.nextElement();
                String name = nested.getName();
                if (!nested.isDirectory() && name.startsWith("META-INF/jars/") && name.toLowerCase().endsWith(".jar")) {
                    Path tmp = Files.createTempFile("judycraft-nested-", ".jar");
                    try (InputStream in = zip.getInputStream(nested)) {
                        Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
                        collectModIds(tmp, ids, depth + 1);
                    } finally {
                        Files.deleteIfExists(tmp);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static Set<String> requiredModIds(Path jarFile) {
        Set<String> required = new HashSet<>();
        try (ZipFile zip = new ZipFile(jarFile.toFile())) {
            ZipEntry entry = zip.getEntry("fabric.mod.json");
            if (entry != null) {
                try (InputStream in = zip.getInputStream(entry)) {
                    String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    Matcher depends = Pattern.compile("\"depends\"\\s*:\\s*\\{([^}]*)\\}").matcher(json);
                    if (depends.find()) {
                        Matcher key = Pattern.compile("\"([^\"]+)\"\\s*:").matcher(depends.group(1));
                        while (key.find()) {
                            String id = key.group(1);
                            if (!id.equals("minecraft") && !id.equals("java") && !id.equals("fabricloader")) {
                                required.add(id);
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return required;
    }

    private static final Set<String> BUILTIN_MOD_IDS = Set.of("minecraft", "java", "fabricloader");

    private static Map<String, Object> readFabricMeta(Path jarFile) {
        try (ZipFile zip = new ZipFile(jarFile.toFile())) {
            ZipEntry entry = zip.getEntry("fabric.mod.json");
            if (entry == null) {
                return null;
            }
            try (InputStream in = zip.getInputStream(entry)) {
                String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                if (!json.isEmpty() && json.charAt(0) == '\uFEFF') {
                    json = json.substring(1);
                }
                return asMap(MiniJson.parse(json));
            }
        } catch (Exception ignored) {
            return null;
        }
    }

    private static LinkedHashMap<String, String> findMissingModDependencies() {
        LinkedHashMap<String, String> missing = new LinkedHashMap<>();
        Path modsDir = activeModsDir();
        if (!Files.isDirectory(modsDir)) {
            return missing;
        }
        List<Path> jars;
        try (Stream<Path> stream = Files.list(modsDir)) {
            jars = stream
                .filter(Files::isRegularFile)
                .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))
                .sorted()
                .toList();
        } catch (IOException ex) {
            return missing;
        }
        Set<String> installed = installedModIds();
        for (Path jar : jars) {
            Map<String, Object> meta = readFabricMeta(jar);
            if (meta == null) {
                continue;
            }
            Map<String, Object> depends = asMap(meta.get("depends"));
            if (depends == null) {
                continue;
            }
            String requester = str(meta, "name", str(meta, "id", jar.getFileName().toString()));
            for (String raw : depends.keySet()) {
                if (raw == null) {
                    continue;
                }
                String depId = raw.trim();
                if (depId.isEmpty() || BUILTIN_MOD_IDS.contains(depId) || installed.contains(depId)) {
                    continue;
                }
                missing.putIfAbsent(depId, requester);
            }
        }
        return missing;
    }

    private static Path findDisabledModJarForId(String modId) {
        Path modsDir = activeModsDir();
        if (!Files.isDirectory(modsDir)) {
            return null;
        }
        try (Stream<Path> stream = Files.list(modsDir)) {
            List<Path> disabled = stream
                .filter(Files::isRegularFile)
                .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar.disabled"))
                .sorted()
                .toList();
            for (Path jar : disabled) {
                Set<String> ids = new HashSet<>();
                collectModIds(jar, ids, 0);
                if (ids.contains(modId)) {
                    return jar;
                }
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private static String urlEncodeQuery(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static String tryModrinthCandidate(String candidate, String modId, Set<String> installedProjects, Set<String> tried) {
        if (candidate == null || candidate.isEmpty() || !candidate.matches("[A-Za-z0-9_.-]+") || !tried.add(candidate)) {
            return "";
        }
        try {
            Map<String, Object> version = pickVersionForProject(candidate);
            Map<String, Object> file = primaryFile(version);
            if (file == null) {
                return "";
            }
            String projectId = str(version, "project_id", candidate);
            if (installedProjects.contains(projectId) || installedProjects.contains(candidate)) {
                return "";
            }
            String url = str(file, "url", "");
            if (url.isEmpty()) {
                return "";
            }
            Path tmp = runDir.resolve(".launcher").resolve("dep-check.jar");
            Files.createDirectories(tmp.getParent());
            try {
                downloadFile(url, tmp);
                Set<String> ids = new HashSet<>();
                collectModIds(tmp, ids, 0);
                if (ids.contains(modId)) {
                    return projectId.isEmpty() ? candidate : projectId;
                }
            } finally {
                Files.deleteIfExists(tmp);
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static String findModrinthProjectForModId(String modId, Set<String> installedProjects) {
        Set<String> tried = new HashSet<>();
        String direct = tryModrinthCandidate(modId, modId, installedProjects, tried);
        if (!direct.isEmpty()) {
            return direct;
        }
        List<String> queries = new ArrayList<>();
        queries.add(modId);
        String normalized = modId.replace('_', ' ').replace('-', ' ').replaceAll("\\s+", " ").trim();
        if (!normalized.isEmpty() && !queries.contains(normalized)) {
            queries.add(normalized);
        }
        String noVersion = normalized.replaceFirst("(?i)[\\s_-]*v?\\d+(?:\\.\\d+)*[a-z]?$", "").trim();
        if (!noVersion.isEmpty() && !queries.contains(noVersion)) {
            queries.add(noVersion);
        }
        String facets = urlEncodeQuery("[[\"versions:26.1\"],[\"project_type:mod\"],[\"categories:fabric\"]]");
        for (String query : queries) {
            try {
                String json = httpGet(MODRINTH_API + "/search?query=" + urlEncodeQuery(query)
                    + "&facets=" + facets + "&limit=6&index=relevance");
                Map<String, Object> root = asMap(MiniJson.parse(json));
                if (root == null) {
                    continue;
                }
                List<String> candidates = new ArrayList<>();
                for (Object o : asList(root.get("hits"))) {
                    Map<String, Object> hit = asMap(o);
                    if (hit == null) {
                        continue;
                    }
                    String slug = str(hit, "slug", "");
                    if (!slug.isEmpty()) {
                        candidates.add(slug);
                    }
                }
                for (Object o : asList(root.get("hits"))) {
                    Map<String, Object> hit = asMap(o);
                    if (hit == null) {
                        continue;
                    }
                    String projectId = str(hit, "project_id", "");
                    if (!projectId.isEmpty()) {
                        candidates.add(projectId);
                    }
                }
                for (String candidate : candidates) {
                    String found = tryModrinthCandidate(candidate, modId, installedProjects, tried);
                    if (!found.isEmpty()) {
                        return found;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return "";
    }

    private static int resolveMissingModIds(Collection<String> extraRequired) throws IOException {
        Path modsDir = activeModsDir();
        Files.createDirectories(modsDir);
        int installedCount = 0;
        Map<String, Path> projectFiles = null;
        Set<String> projects = null;
        for (int guard = 0; guard < 24; guard++) {
            Set<String> installed = installedModIds();
            LinkedHashMap<String, String> missing = findMissingModDependencies();
            if (extraRequired != null) {
                for (String raw : extraRequired) {
                    if (raw == null) {
                        continue;
                    }
                    String id = raw.trim();
                    if (id.isEmpty() || BUILTIN_MOD_IDS.contains(id)) {
                        continue;
                    }
                    if (!installed.contains(id)) {
                        missing.putIfAbsent(id, "Kütüphane");
                    }
                }
            }
            if (missing.isEmpty()) {
                return installedCount;
            }
            String target = null;
            if (extraRequired != null) {
                for (String raw : extraRequired) {
                    String id = raw == null ? "" : raw.trim();
                    if (!id.isEmpty() && missing.containsKey(id)) {
                        target = id;
                        break;
                    }
                }
            }
            if (target == null) {
                target = missing.keySet().iterator().next();
            }
            Path disabledJar = findDisabledModJarForId(target);
            if (disabledJar != null) {
                String name = disabledJar.getFileName().toString();
                String enabledName = name.substring(0, name.length() - ".disabled".length());
                Path enabled = disabledJar.resolveSibling(enabledName);
                Files.move(disabledJar, enabled, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("[Judycraft] Kütüphane etkinleştirildi: " + enabledName);
                installedCount++;
                continue;
            }
            if (projectFiles == null) {
                projectFiles = installedProjectFiles();
                projects = new HashSet<>(projectFiles.keySet());
            }
            String projectId = findModrinthProjectForModId(target, projects);
            if (projectId.isEmpty() && target.startsWith("fabric-")) {
                projectId = tryModrinthCandidate(FABRIC_API_PROJECT_ID, target, projects, new HashSet<>());
            }
            if (projectId.isEmpty()) {
                throw new IOException("Modrinth'te uygun kütüphane bulunamadı: " + target);
            }
            installedCount += installProject(projectId, projects, projectFiles, 0, message -> { });
            if (!installedModIds().contains(target)) {
                throw new IOException("Kütüphane kuruldu ama mod kimliği bulunamadı: " + target);
            }
            System.out.println("[Judycraft] Eksik kütüphane indirildi: " + target + " (" + projectId + ")");
        }
        throw new IOException("Kütüphane bağımlılıkları çözülemedi");
    }

    private static int autoResolveMissingModDependencies() throws IOException {
        LinkedHashMap<String, String> missing = findMissingModDependencies();
        if (missing.isEmpty()) {
            return 0;
        }
        System.out.println("[Judycraft] Eksik kütüphaneler: " + String.join(", ", missing.keySet()));
        return resolveMissingModIds(missing.keySet());
    }

    private static class GameLogDiagnosis {
        final List<String> missingModIds = new ArrayList<>();
        final List<String> errorLines = new ArrayList<>();
        String title = "Oyun Hatası";
        String message = "";
        String crashReport = "";
        boolean resolutionFailure = false;
        boolean unfixable = false;

        boolean canAutoFix() {
            return resolutionFailure && !unfixable && !missingModIds.isEmpty();
        }

        String dialogText(int exitCode) {
            StringBuilder sb = new StringBuilder();
            if (message == null || message.isBlank()) {
                sb.append("Oyun hata koduyla kapandı: ").append(exitCode);
            } else {
                sb.append(message);
            }
            if (!crashReport.isEmpty()) {
                sb.append("\n\nHata raporu: ").append(crashReport);
            }
            sb.append("\nGünlük: ").append(logFile);
            return sb.toString();
        }
    }

    private static String cleanLogLine(String line) {
        String s = line == null ? "" : line.trim();
        for (int i = 0; i < 4 && s.startsWith("["); i++) {
            int end = s.indexOf(']');
            if (end < 0) {
                break;
            }
            s = s.substring(end + 1).trim();
        }
        return s;
    }

    private static String cleanCrashLine(String line) {
        return line == null ? "" : line.trim().replaceAll("\\s+", " ");
    }

    private static void addUnique(List<String> list, String value) {
        String v = value == null ? "" : value.trim();
        if (!v.isEmpty() && !list.contains(v) && list.size() < 12) {
            list.add(v);
        }
    }

    private static String extractMissingModId(String line) {
        Matcher m = Pattern.compile("requires\\s+.+?\\s+of\\s+mod\\s+'[^']+'\\s*\\(([^)]+)\\)", Pattern.CASE_INSENSITIVE).matcher(line);
        if (m.find()) {
            return m.group(1).trim();
        }
        m = Pattern.compile("requires\\s+.+?\\s+of\\s+'?([A-Za-z0-9_.-]+)'?(?:\\s*\\([^)]*\\))?(?:,|\\s+which is missing)", Pattern.CASE_INSENSITIVE).matcher(line);
        if (m.find()) {
            return m.group(1).trim();
        }
        return "";
    }

    private static void classifyBuiltinFailure(GameLogDiagnosis diag, String modId, String detail) {
        diag.unfixable = true;
        if ("java".equalsIgnoreCase(modId)) {
            diag.title = "Java Uyumsuz";
            diag.message = "Java sürümü bu mod için yeterli değil.\n\n• " + detail;
        } else {
            diag.title = "Mod Uyumsuz";
            diag.message = "Mod oyun sürümüyle (" + modId + ") uyumlu değil.\n\n• " + detail;
        }
        addUnique(diag.errorLines, detail);
    }

    private static void analyzeFabricResolutionText(String text, GameLogDiagnosis diag) {
        if (text == null || text.isEmpty()) {
            return;
        }
        String[] lines = text.split("\\r?\\n");
        for (String raw : lines) {
            String cleaned = cleanLogLine(raw);
            if (cleaned.isEmpty()) {
                continue;
            }
            String lower = cleaned.toLowerCase(Locale.ROOT);
            if (lower.contains("mod resolution failed")
                    || lower.contains("incompatible mods found")
                    || lower.contains("unmet dependency listing")
                    || lower.contains("missing or unsupported mandatory dependencies")) {
                diag.resolutionFailure = true;
            }
            Matcher modIdMissing = Pattern.compile("mod id\\s*:\\s*'([^']+)'.*?\\[missing\\]", Pattern.CASE_INSENSITIVE).matcher(cleaned);
            if (modIdMissing.find()) {
                String id = modIdMissing.group(1).trim();
                diag.resolutionFailure = true;
                if (BUILTIN_MOD_IDS.contains(id)) {
                    classifyBuiltinFailure(diag, id, cleaned);
                } else if (!id.isEmpty()) {
                    addUnique(diag.missingModIds, id);
                }
                continue;
            }
            if (lower.contains(" recommends ")) {
                continue;
            }
            if (lower.contains(" requires ") && lower.contains("which is missing")) {
                String id = extractMissingModId(cleaned);
                diag.resolutionFailure = true;
                if (id.isEmpty()) {
                    addUnique(diag.errorLines, cleaned);
                    diag.unfixable = true;
                } else if (BUILTIN_MOD_IDS.contains(id)) {
                    classifyBuiltinFailure(diag, id, cleaned);
                } else {
                    addUnique(diag.missingModIds, id);
                }
                continue;
            }
            if (lower.contains(" requires ") && (lower.contains("only the wrong version")
                    || lower.contains("which is disabled for this environment")
                    || lower.contains("loaded due to other constraints"))) {
                diag.resolutionFailure = true;
                String targetId = extractMissingModId(cleaned);
                if (!targetId.isEmpty() && BUILTIN_MOD_IDS.contains(targetId)) {
                    classifyBuiltinFailure(diag, targetId, cleaned);
                } else {
                    diag.unfixable = true;
                    addUnique(diag.errorLines, cleaned);
                }
                continue;
            }
            if (lower.contains(" is incompatible with ") && (lower.contains("conflicting version") || lower.contains("yet"))) {
                diag.resolutionFailure = true;
                diag.unfixable = true;
                addUnique(diag.errorLines, cleaned);
                continue;
            }
            if (lower.contains(" conflicts with ") && lower.contains("which is present")) {
                diag.resolutionFailure = true;
                diag.unfixable = true;
                addUnique(diag.errorLines, cleaned);
            }
        }
    }

    private static String readTextLimited(Path file, int maxBytes) {
        try {
            if (file == null || !Files.isRegularFile(file)) {
                return "";
            }
            byte[] all = Files.readAllBytes(file);
            if (all.length <= maxBytes) {
                return new String(all, StandardCharsets.UTF_8);
            }
            int head = Math.min(maxBytes / 3, all.length);
            int tail = maxBytes - head;
            return new String(all, 0, head, StandardCharsets.UTF_8)
                + "\n...\n"
                + new String(all, all.length - tail, tail, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
            return "";
        }
    }

    private static Path newestCrashReport(long launchStamp) {
        Path dir = activeGameDir().resolve("crash-reports");
        if (!Files.isDirectory(dir)) {
            return null;
        }
        Path newest = null;
        long best = Long.MIN_VALUE;
        try (Stream<Path> stream = Files.list(dir)) {
            List<Path> reports = stream
                .filter(Files::isRegularFile)
                .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).startsWith("crash-"))
                .toList();
            for (Path p : reports) {
                long modified = Files.getLastModifiedTime(p).toMillis();
                if (modified >= launchStamp - 5000 && modified > best) {
                    best = modified;
                    newest = p;
                }
            }
        } catch (IOException ignored) {
        }
        return newest;
    }

    private static Map<String, String> modNamesById() {
        Map<String, String> names = new LinkedHashMap<>();
        Path modsDir = activeModsDir();
        if (!Files.isDirectory(modsDir)) {
            return names;
        }
        try (Stream<Path> stream = Files.list(modsDir)) {
            List<Path> files = stream
                .filter(Files::isRegularFile)
                .filter(p -> {
                    String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
                    return n.endsWith(".jar") || n.endsWith(".jar.disabled");
                })
                .toList();
            for (Path file : files) {
                Map<String, Object> meta = readFabricMeta(file);
                if (meta == null) {
                    continue;
                }
                String id = str(meta, "id", "");
                String name = str(meta, "name", id);
                if (!id.isEmpty() && !name.isEmpty()) {
                    names.putIfAbsent(id, name);
                }
            }
        } catch (IOException ignored) {
        }
        return names;
    }

    private static String modLabel(String id, Map<String, String> names) {
        String name = names.get(id);
        if (name == null || name.equalsIgnoreCase(id)) {
            return id;
        }
        return name + " (" + id + ")";
    }

    private static String firstLineContaining(String text, String needle) {
        if (text == null) {
            return "";
        }
        for (String line : text.split("\\r?\\n")) {
            if (line.contains(needle)) {
                return line;
            }
        }
        return "";
    }

    private static String firstLineContainingAny(String text, String... needles) {
        if (text == null) {
            return "";
        }
        for (String line : text.split("\\r?\\n")) {
            for (String needle : needles) {
                if (line.contains(needle)) {
                    return line;
                }
            }
        }
        return "";
    }

    private static void analyzeCrashReportText(String text, GameLogDiagnosis diag, Map<String, String> names) {
        if (text == null || text.isEmpty()) {
            return;
        }
        String description = "";
        Matcher descMatcher = Pattern.compile("(?m)^Description:\\s*(.+)$").matcher(text);
        if (descMatcher.find()) {
            description = descMatcher.group(1).trim();
        }
        if (text.contains("InjectionError") || text.contains("MixinTransformerError")
                || text.contains("Mixin apply failed") || text.contains("Mixin transformation of")) {
            String modId = "";
            Matcher modMatcher = Pattern.compile("from mod\\s+([A-Za-z0-9_.-]+)").matcher(text);
            if (modMatcher.find()) {
                modId = modMatcher.group(1);
            }
            String target = "";
            Matcher targetMatcher = Pattern.compile("Mixin transformation of\\s+([A-Za-z0-9_.$]+) failed").matcher(text);
            if (targetMatcher.find()) {
                target = targetMatcher.group(1);
            } else {
                Matcher mixinMatcher = Pattern.compile("Mixin (?:apply failed for|injection failure in)\\s+([A-Za-z0-9_.$]+)").matcher(text);
                if (mixinMatcher.find()) {
                    target = mixinMatcher.group(1);
                }
            }
            diag.title = "Mod Çakışması";
            StringBuilder sb = new StringBuilder("İki mod birbiriyle çakışıyor ya da bir mod oyun sürümüyle uyumsuz.\n\n");
            if (!modId.isEmpty()) {
                sb.append("• Sorunlu mod: ").append(modLabel(modId, names)).append("\n");
            }
            if (!target.isEmpty()) {
                sb.append("• Mixin hedefi: ").append(target).append("\n");
            }
            sb.append("\nBu modu Modlar sekmesinden kapatın ya da güncelleyin.");
            diag.message = sb.toString();
            diag.unfixable = true;
            return;
        }
        String javaLine = firstLineContaining(text, "UnsupportedClassVersionError");
        if (javaLine.isEmpty()) {
            Matcher jm = Pattern.compile("(?im)^.*requires\\s+.*\\bof\\s+java\\b.*$").matcher(text);
            if (jm.find()) {
                javaLine = jm.group().trim();
            }
        }
        if (!javaLine.isEmpty()) {
            diag.title = "Java Uyumsuz";
            diag.message = "Java sürümü bu mod için yeterli değil.\n\n• " + cleanCrashLine(cleanLogLine(javaLine));
            diag.unfixable = true;
            return;
        }
        Matcher nc = Pattern.compile("(?:NoClassDefFoundError|ClassNotFoundException):\\s*([^\\s]+)").matcher(text);
        if (nc.find()) {
            diag.title = "Eksik Kütüphane";
            diag.message = "Oyun bir sınıfı bulamadı: " + nc.group(1)
                + "\n\nBu genellikle eksik bir kütüphane veya uyumsuz bir mod sürümü demektir."
                + "\nEksik kütüphaneyi kurun ya da ilgili modu kapatın/güncelleyin.";
            diag.unfixable = true;
            return;
        }
        String versionLine = firstLineContainingAny(text, "NoSuchMethodError:", "NoSuchFieldError:", "IncompatibleClassChangeError", "AbstractMethodError");
        if (!versionLine.isEmpty()) {
            diag.title = "Mod Sürümü Uyumsuz";
            diag.message = "Bir mod oyunla veya başka bir modla uyumsuz.\n\n• " + cleanCrashLine(versionLine)
                + "\n\nSorunlu modu kapatın ya da güncelleyin.";
            diag.unfixable = true;
            return;
        }
        String exceptionLine = "";
        Matcher em = Pattern.compile("(?m)^(?:Caused by:\\s*)?((?:[A-Za-z_$][\\w$]*\\.)+[A-Za-z_$][\\w$]*(?:Exception|Error)(?::.*)?)$").matcher(text);
        if (em.find()) {
            exceptionLine = em.group(1).trim();
        }
        diag.title = "Oyun Hatası";
        StringBuilder sb = new StringBuilder();
        if (!description.isEmpty()) {
            sb.append("Aşama: ").append(description).append("\n");
        }
        if (!exceptionLine.isEmpty()) {
            sb.append("Hata: ").append(exceptionLine);
        }
        if (sb.length() == 0) {
            diag.message = "Oyun beklenmeyen bir hata yüzünden kapandı.";
        } else {
            diag.message = sb.toString();
        }
    }

    private static void analyzeLogForFatal(String logText, GameLogDiagnosis diag, Map<String, String> names, int exitCode) {
        if (logText == null || logText.isEmpty()) {
            return;
        }
        String[] lines = logText.split("\\r?\\n");
        int start = Math.max(0, lines.length - 250);
        String tail = String.join("\n", Arrays.copyOfRange(lines, start, lines.length));
        if (tail.contains("InjectionError") || tail.contains("MixinTransformerError")
                || tail.contains("Mixin apply failed") || tail.contains("Mixin transformation of")) {
            analyzeCrashReportText(tail, diag, names);
            if (!diag.message.isEmpty()) {
                return;
            }
        }
        String javaLine = firstLineContaining(tail, "UnsupportedClassVersionError");
        if (!javaLine.isEmpty()) {
            diag.title = "Java Uyumsuz";
            diag.message = "Java sürümü bu mod için yeterli değil.\n\n• " + cleanCrashLine(cleanLogLine(javaLine));
            diag.unfixable = true;
            return;
        }
        for (int i = lines.length - 1; i >= Math.max(0, lines.length - 80); i--) {
            String line = lines[i];
            String cleaned = cleanLogLine(line);
            String lower = cleaned.toLowerCase(Locale.ROOT);
            if (lower.contains("error loading class") || line.contains("/WARN]")) {
                continue;
            }
            if (cleaned.contains("NoClassDefFoundError:") || cleaned.contains("NoSuchMethodError")
                    || cleaned.contains("NoSuchFieldError") || cleaned.contains("IncompatibleClassChangeError")
                    || cleaned.contains("AbstractMethodError")) {
                boolean missingClass = cleaned.contains("NoClassDefFoundError");
                diag.title = missingClass ? "Eksik Kütüphane" : "Mod Sürümü Uyumsuz";
                diag.message = (missingClass ? "Oyun bir sınıfı bulamadı.\n\n• " : "Bir mod oyunla veya başka bir modla uyumsuz.\n\n• ")
                    + cleaned + "\n\nEksik kütüphaneyi kurun ya da ilgili modu kapatın/güncelleyin.";
                diag.unfixable = true;
                return;
            }
        }
        String lastLine = "";
        for (int i = lines.length - 1; i >= Math.max(0, lines.length - 40); i--) {
            String cleaned = cleanLogLine(lines[i]);
            if (!cleaned.isEmpty() && !cleaned.startsWith("at ") && !cleaned.startsWith("...")) {
                String lower = cleaned.toLowerCase(Locale.ROOT);
                if (lower.contains("failed to fetch user properties") || lower.contains("realms")) {
                    continue;
                }
                lastLine = cleaned;
                break;
            }
        }
        diag.title = "Oyun Hatası";
        diag.message = "Oyun hata koduyla kapandı: " + exitCode
            + (lastLine.isEmpty() ? "" : "\n\nSon günlük satırı: " + cleanCrashLine(lastLine));
    }

    private static void buildResolutionMessage(GameLogDiagnosis diag) {
        if ("Java Uyumsuz".equals(diag.title) || "Mod Uyumsuz".equals(diag.title)) {
            if (diag.message == null || diag.message.isBlank()) {
                diag.message = String.join("\n", diag.errorLines);
            }
            return;
        }
        diag.title = "Mod Çakışması";
        StringBuilder sb = new StringBuilder("Oyun modlar arasındaki bir sorun yüzünden açılmadı.\n\n");
        int count = 0;
        for (String line : diag.errorLines) {
            if (count++ >= 5) {
                break;
            }
            sb.append("• ").append(line).append("\n");
        }
        sb.append("\nModlardan birini kapatın ya da güncelleyin.");
        diag.message = sb.toString();
    }

    private static GameLogDiagnosis analyzeGameFailure(int exitCode, long launchStamp) {
        GameLogDiagnosis diag = new GameLogDiagnosis();
        String logText = readTextLimited(logFile, 2_000_000);
        analyzeFabricResolutionText(logText, diag);
        if (!diag.canAutoFix()) {
            if (diag.resolutionFailure && diag.unfixable && !diag.errorLines.isEmpty()) {
                buildResolutionMessage(diag);
            } else {
                Path crash = newestCrashReport(launchStamp);
                if (crash != null) {
                    Map<String, String> names = modNamesById();
                    analyzeCrashReportText(readTextLimited(crash, 400_000), diag, names);
                    diag.crashReport = crash.toString();
                }
                if (diag.message.isEmpty()) {
                    if (diag.resolutionFailure && !diag.errorLines.isEmpty()) {
                        buildResolutionMessage(diag);
                    } else {
                        analyzeLogForFatal(logText, diag, modNamesById(), exitCode);
                    }
                }
            }
        }
        if (diag.message.isEmpty() && !diag.canAutoFix()) {
            diag.title = "Oyun Hatası";
            diag.message = "Oyun hata koduyla kapandı: " + exitCode
                + "\n\nGünlükte belirgin bir mod veya Java hatası bulunamadı.";
        }
        return diag;
    }

    private static boolean hasFabricResolutionFailureMarker(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        return lower.contains("which is missing!")
            || lower.contains("but only the wrong version")
            || lower.contains("mod resolution failed")
            || lower.contains("incompatible mods found")
            || lower.contains("missing or unsupported mandatory dependencies")
            || lower.contains("unmet dependency listing");
    }

    private static void startFabricFailureWatcher(Process process, long startOffset, AtomicBoolean flag) {
        Thread t = new Thread(() -> {
            long deadline = System.currentTimeMillis() + 120_000L;
            try (RandomAccessFile raf = new RandomAccessFile(logFile.toFile(), "r")) {
                long offset = Math.max(0, startOffset);
                raf.seek(offset);
                StringBuilder fresh = new StringBuilder();
                while (process.isAlive() && System.currentTimeMillis() < deadline) {
                    long len = raf.length();
                    if (len < offset) {
                        offset = 0;
                        raf.seek(0);
                        fresh.setLength(0);
                    }
                    if (len > raf.getFilePointer()) {
                        byte[] buf = new byte[(int) Math.min(65536, len - raf.getFilePointer())];
                        int read = raf.read(buf);
                        if (read > 0) {
                            fresh.append(new String(buf, 0, read, StandardCharsets.UTF_8));
                            if (fresh.length() > 300_000) {
                                fresh.delete(0, fresh.length() - 200_000);
                            }
                            offset = raf.getFilePointer();
                            if (hasFabricResolutionFailureMarker(fresh.toString())) {
                                Thread.sleep(800);
                                flag.set(true);
                                process.destroy();
                                break;
                            }
                        }
                    } else {
                        Thread.sleep(300);
                    }
                }
            } catch (InterruptedException ignored) {
            } catch (Exception ignored) {
            }
        }, "Judycraft-FabricLogWatcher");
        t.setDaemon(true);
        t.start();
    }

    private static void checkModUpdates() {
        Thread thread = new Thread(() -> {
            setStatus("Güncellemeler kontrol ediliyor...");
            try {
                Path modsDir = activeModsDir();
                Files.createDirectories(modsDir);
                List<Path> jars;
                try (Stream<Path> stream = Files.list(modsDir)) {
                    jars = stream
                        .filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".jar"))
                        .sorted()
                        .toList();
                }
                if (jars.isEmpty()) {
                    setStatus("Kurulu mod yok");
                    SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame, "Kurulu mod yok. Önce bir mod indir.", "Mod Güncellemeleri", JOptionPane.INFORMATION_MESSAGE));
                    return;
                }
                Map<String, Path> hashToPath = new LinkedHashMap<>();
                for (Path jar : jars) {
                    try {
                        hashToPath.put(sha1(jar), jar);
                    } catch (Exception ignored) {
                    }
                }
                StringBuilder hashes = new StringBuilder("[");
                boolean first = true;
                for (String hash : hashToPath.keySet()) {
                    if (!first) {
                        hashes.append(',');
                    }
                    hashes.append('"').append(hash).append('"');
                    first = false;
                }
                hashes.append(']');
                String body = "{\"hashes\":" + hashes + ",\"algorithm\":\"sha1\",\"loaders\":[\"fabric\"],\"game_versions\":[\"26.1\"]}";
                String response = httpPostJson(MODRINTH_API + "/version_files/update", body);
                Map<String, Object> updates = asMap(MiniJson.parse(response));
                List<String> updated = new ArrayList<>();
                if (updates != null) {
                    for (Map.Entry<String, Object> entry : updates.entrySet()) {
                        Path current = hashToPath.get(entry.getKey());
                        Map<String, Object> version = asMap(entry.getValue());
                        if (current == null || version == null) {
                            continue;
                        }
                        Map<String, Object> file = primaryFile(version);
                        if (file == null) {
                            continue;
                        }
                        String newSha = fileSha1(file);
                        if (newSha.isEmpty() || newSha.equalsIgnoreCase(entry.getKey())) {
                            continue;
                        }
                        String fileName = str(file, "filename", "");
                        String url = str(file, "url", "");
                        if (fileName.isEmpty() || url.isEmpty() || fileName.contains("/") || fileName.contains("\\")) {
                            continue;
                        }
                        Path target = modsDir.resolve(fileName);
                        Path part = modsDir.resolve(fileName + ".part");
                        downloadFile(url, part);
                        Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
                        if (!current.toAbsolutePath().normalize().equals(target.toAbsolutePath().normalize())) {
                            Files.deleteIfExists(current);
                        }
                        updated.add(current.getFileName().toString() + " → " + fileName);
                    }
                }
                final List<String> changed = updated;
                SwingUtilities.invokeLater(() -> {
                    scanMods();
                    if (changed.isEmpty()) {
                        statusLabel.setText("Tüm modlar güncel");
                        JOptionPane.showMessageDialog(frame, "Tüm modlar güncel.", "Mod Güncellemeleri", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        statusLabel.setText(changed.size() + " mod güncellendi");
                        JOptionPane.showMessageDialog(frame, "Güncellendi:\n- " + String.join("\n- ", changed), "Mod Güncellemeleri", JOptionPane.INFORMATION_MESSAGE);
                    }
                });
            } catch (Throwable ex) {
                setStatus("Güncelleme kontrolü başarısız");
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame, "Güncelleme kontrol edilemedi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE));
            }
        }, "Judycraft-ModUpdate");
        thread.setDaemon(true);
        thread.start();
    }

    private static HttpURLConnection openConnection(String url) throws IOException {
        return openConnection(url, 15000, 60000);
    }

    private static HttpURLConnection openConnection(String url, int connectTimeoutMs, int readTimeoutMs) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setInstanceFollowRedirects(true);
        connection.setConnectTimeout(connectTimeoutMs);
        connection.setReadTimeout(readTimeoutMs);
        connection.setRequestProperty("User-Agent", "JudycraftLauncher/1.0 (local)");
        return connection;
    }

    private static String httpGet(String url) throws IOException {
        HttpURLConnection connection = openConnection(url);
        connection.setRequestProperty("Accept", "application/json");
        int code = connection.getResponseCode();
        if (code < 200 || code >= 300) {
            throw new IOException("HTTP " + code);
        }
        try (InputStream in = connection.getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void downloadFile(String url, Path target) throws IOException {
        Files.createDirectories(target.getParent());
        HttpURLConnection connection = openConnection(url);
        int code = connection.getResponseCode();
        if (code < 200 || code >= 300) {
            throw new IOException("HTTP " + code + " - " + url);
        }
        try (InputStream in = connection.getInputStream(); OutputStream out = Files.newOutputStream(target)) {
            in.transferTo(out);
        }
    }

    private static Path fabricLibrariesDir() {
        return gameDataRoot.resolve("fabric-libraries");
    }

    private static Path fabricProfileFile() {
        return fabricLibrariesDir().resolve("fabric-profile.json");
    }

    private static void ensureFabricLibraries() throws IOException {
        Path dir = fabricLibrariesDir();
        Files.createDirectories(dir);
        Path profile = fabricProfileFile();
        if (!Files.isRegularFile(profile) || Files.size(profile) < 20) {
            downloadFile(FABRIC_PROFILE_URL, profile);
        }
        String json = Files.readString(profile, StandardCharsets.UTF_8);
        Matcher libraryMatcher = Pattern.compile("\\{[^{}]*\"name\"\\s*:\\s*\"([^\"]+)\"[^{}]*\\}").matcher(json);
        while (libraryMatcher.find()) {
            String object = libraryMatcher.group();
            Matcher urlMatcher = Pattern.compile("\"url\"\\s*:\\s*\"([^\"]+)\"").matcher(object);
            if (!urlMatcher.find()) {
                continue;
            }
            String[] parts = libraryMatcher.group(1).split(":");
            if (parts.length < 3) {
                continue;
            }
            String group = parts[0];
            String artifact = parts[1];
            String version = parts[parts.length - 1];
            String rel = group.replace('.', '/') + "/" + artifact + "/" + version + "/" + artifact + "-" + version + ".jar";
            Path target = dir.resolve(rel.replace('/', File.separatorChar));
            if (!Files.isRegularFile(target) || Files.size(target) < 100) {
                downloadFile(urlMatcher.group(1).replaceAll("/+$", "") + "/" + rel, target);
            }
        }
    }

    private static String fabricProfileValue(String key, String fallback) {
        try {
            Path profile = fabricProfileFile();
            if (Files.isRegularFile(profile)) {
                String json = Files.readString(profile, StandardCharsets.UTF_8);
                Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
                if (m.find()) {
                    return m.group(1);
                }
            }
        } catch (IOException ignored) {
        }
        return fallback;
    }

    private static BufferedImage loadSkinImage() {
        Path local = skinFile();
        if (Files.isRegularFile(local)) {
            try {
                BufferedImage image = ImageIO.read(local.toFile());
                if (image != null) {
                    return image;
                }
            } catch (IOException ignored) {
            }
        }
        try {
            Path originalJar = gameDataRoot.resolve("26.1").resolve("26.1.jar");
            if (Files.isRegularFile(originalJar)) {
                try (ZipFile zip = new ZipFile(originalJar.toFile())) {
                    ZipEntry entry = zip.getEntry("assets/minecraft/textures/entity/player/wide/steve.png");
                    if (entry != null) {
                        try (InputStream in = zip.getInputStream(entry)) {
                            return ImageIO.read(in);
                        }
                    }
                }
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private static Image loadImageFile(Path path) {
        try {
            if (Files.isRegularFile(path)) {
                return ImageIO.read(path.toFile());
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private static void onLaunch() {
        if (!isValidName(currentUsername)) {
            return;
        }
        int width = 1280;
        int height = 720;
        if (resolutionToggle.isSelected()) {
            try {
                width = Integer.parseInt(widthField.getText().trim());
                height = Integer.parseInt(heightField.getText().trim());
            } catch (NumberFormatException e) {
                width = 0;
            }
            if (width < 320 || height < 240 || width > 7680 || height > 4320) {
                JOptionPane.showMessageDialog(frame, "Çözünürlük geçersiz. Örnek: 1280 x 720", "Hata", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        prepareSpecialServerForLaunch();
        writeUsername(currentUsername);
        writeModel();
        saveProps();
        if (specialServerVisible && specialServerModded && !specialServerMods.isEmpty()) {
            List<String> missingMods = missingSpecialServerModNames();
            if (!missingMods.isEmpty()) {
                int answer = JOptionPane.showConfirmDialog(
                    frame,
                    "Bu sunucu için zorunlu mod eksik:\n\n• " + String.join("\n• ", missingMods)
                        + "\n\nMod indirilsin mi? İndirilmeden sunucuya girilmez.",
                    "Zorunlu Mod",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                if (answer != JOptionPane.YES_OPTION) {
                    statusLabel.setText("Zorunlu mod eksik: " + String.join(", ", missingMods) + " — giriş yapılmadı");
                    return;
                }
            }
        }
        gameRunning = true;
        updateLaunchEnabled();
        statusLabel.setText("Hazırlanıyor...");
        final int useWidth = width;
        final int useHeight = height;
        Thread thread = new Thread(() -> {
            try {
                if (specialServerVisible && specialServerModded && !specialServerMods.isEmpty()) {
                    try {
                        downloadSpecialServerRequirements(message -> SwingUtilities.invokeLater(() -> {
                            if (statusLabel != null) {
                                statusLabel.setText(message);
                            }
                        }));
                    } catch (Exception reqEx) {
                        throw new IOException("Sunucu gereksinimleri indirilemedi: " + reqEx.getMessage(), reqEx);
                    }
                    SwingUtilities.invokeLater(() -> {
                        scanMods();
                        updateSpecialServerStateLabel();
                    });
                }
                if (Files.isRegularFile(skinFile())) {
                    uploadSkinSet();
                }
                int attempts = 0;
                while (true) {
                    long launchStamp = System.currentTimeMillis();
                    AtomicBoolean fabricFailure = new AtomicBoolean(false);
                    Process process = startGame(useWidth, useHeight, resolutionToggle.isSelected());
                    startFabricFailureWatcher(process, 0L, fabricFailure);
                    startLoginWatcher(process);
                    SwingUtilities.invokeLater(() -> {
                        if (statusLabel != null) {
                            statusLabel.setText("Oyun çalışıyor...");
                        }
                        if (launcherPanel != null) {
                            launcherPanel.stopAnimation();
                        }
                        if (frame != null) {
                            frame.setVisible(false);
                        }
                    });
                    int code = process.waitFor();
                    boolean fabricDetected = fabricFailure.get();
                    if (code == 0 && !fabricDetected) {
                        SwingUtilities.invokeLater(() -> {
                            if (frame != null) {
                                frame.setVisible(true);
                            }
                            if (launcherPanel != null) {
                                launcherPanel.startAnimation();
                            }
                            gameRunning = false;
                            updateLaunchEnabled();
                            if (statusLabel != null) {
                                statusLabel.setText("Oyun kapandı (çıkış kodu 0)");
                            }
                        });
                        break;
                    }
                    int effectiveCode = code == 0 ? 1 : code;
                    GameLogDiagnosis diagnosis = analyzeGameFailure(effectiveCode, launchStamp);
                    if (fabricEnabled && attempts < 2 && diagnosis.canAutoFix()) {
                        attempts++;
                        boolean fixed = false;
                        String fixError = "";
                        try {
                            int added = resolveMissingModIds(diagnosis.missingModIds);
                            fixed = added > 0;
                            if (!fixed) {
                                fixError = "Kütüphane zaten kurulu görünüyor ama oyun yine bulamadı.";
                            }
                        } catch (Exception fixEx) {
                            fixError = fixEx.getMessage();
                        }
                        if (fixed) {
                            System.out.println("[Judycraft] Eksik kütüphaneler indirildi, oyun yeniden başlatılıyor.");
                            SwingUtilities.invokeLater(() -> {
                                scanMods();
                                updateSpecialServerStateLabel();
                            });
                            Thread.sleep(350);
                            continue;
                        }
                        diagnosis.title = "Eksik Kütüphane";
                        diagnosis.message = "Eksik kütüphane otomatik indirilemedi: "
                            + String.join(", ", diagnosis.missingModIds)
                            + (fixError == null || fixError.isBlank() ? "" : "\nSebep: " + fixError);
                        diagnosis.unfixable = true;
                    } else if (diagnosis.canAutoFix()) {
                        diagnosis.title = "Eksik Kütüphane";
                        diagnosis.message = "Eksik kütüphaneler otomatik indirilemedi: "
                            + String.join(", ", diagnosis.missingModIds);
                        diagnosis.unfixable = true;
                    }
                    final int finalCode = effectiveCode;
                    final GameLogDiagnosis finalDiagnosis = diagnosis;
                    SwingUtilities.invokeLater(() -> {
                        if (frame != null) {
                            frame.setVisible(true);
                        }
                        if (launcherPanel != null) {
                            launcherPanel.startAnimation();
                        }
                        gameRunning = false;
                        updateLaunchEnabled();
                        if (statusLabel != null) {
                            statusLabel.setText(finalDiagnosis.title + " (çıkış kodu " + finalCode + ")");
                        }
                        JOptionPane.showMessageDialog(
                            frame,
                            finalDiagnosis.dialogText(finalCode),
                            finalDiagnosis.title,
                            JOptionPane.ERROR_MESSAGE
                        );
                    });
                    break;
                }
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    if (frame != null) {
                        frame.setVisible(true);
                    }
                    if (launcherPanel != null) {
                        launcherPanel.startAnimation();
                    }
                    gameRunning = false;
                    updateLaunchEnabled();
                    if (statusLabel != null) {
                        statusLabel.setText("Başlatılamadı");
                    }
                    JOptionPane.showMessageDialog(frame, "Başlatılamadı: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "Judycraft-Launch");
        thread.setDaemon(true);
        thread.start();
    }

    private static void ensureSpeakerMod(Path gameDir) {
        try {
            byte[] desired;
            try (InputStream in = JudycraftLauncher.class.getResourceAsStream(SPEAKER_MOD_RESOURCE)) {
                if (in == null) {
                    return;
                }
                desired = in.readAllBytes();
            }
            Path modsDir = gameDir.resolve("mods");
            Files.createDirectories(modsDir);
            List<Path> oldMods = new ArrayList<>();
            try (Stream<Path> stream = Files.list(modsDir)) {
                stream.forEach(path -> {
                    String name = path.getFileName().toString();
                    if (name.startsWith("judyspeakers-fabric-") && !name.equals(SPEAKER_MOD_FILE)) {
                        oldMods.add(path);
                    }
                });
            }
            for (Path old : oldMods) {
                try {
                    Files.deleteIfExists(old);
                } catch (IOException ignored) {
                }
            }
            Path target = modsDir.resolve(SPEAKER_MOD_FILE);
            boolean same = false;
            if (Files.isRegularFile(target)) {
                try {
                    same = Arrays.equals(Files.readAllBytes(target), desired);
                } catch (IOException ignored) {
                }
            }
            if (!same) {
                Path tmp = modsDir.resolve(SPEAKER_MOD_FILE + ".tmp");
                Files.write(tmp, desired);
                try {
                    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (IOException atomicFailed) {
                    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (Exception e) {
            System.err.println("Hoparlör modu hazırlanamadı: " + e.getMessage());
        }
    }

    private static Process startGame() throws Exception {
        int width = 1280;
        int height = 720;
        boolean custom = "true".equalsIgnoreCase(props.getProperty("customResolution", "false"));
        if (custom) {
            try {
                width = Integer.parseInt(props.getProperty("width", "1280").trim());
                height = Integer.parseInt(props.getProperty("height", "720").trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return startGame(width, height, custom);
    }

    private static Process startGame(int width, int height, boolean customResolution) throws Exception {
        Path overlayJar = gameDataRoot.resolve("build").resolve("libs").resolve("judycraft-26.1.jar");
        if (!Files.isRegularFile(overlayJar)) {
            throw new IOException("Oyun derlenmemiş. Önce 'gradlew.bat build' çalıştır.\nEksik: " + overlayJar);
        }
        Path originalJar = gameDataRoot.resolve("26.1").resolve("26.1.jar");
        if (!Files.isRegularFile(originalJar)) {
            throw new IOException("Oyun jar'ı bulunamadı: " + originalJar);
        }
        Path workDir = runDir.resolve(".launcher");
        Files.createDirectories(workDir);
        Path unsignedJar = workDir.resolve("26.1-unsigned.jar");
        ensureUnsignedJar(originalJar, overlayJar, unsignedJar);
        Path nativesDir = workDir.resolve("natives");
        extractNatives(nativesDir);

        Path gameDir = activeGameDir();
        Files.createDirectories(gameDir);
        Files.createDirectories(gameDir.resolve("mods"));
        ensureSpeakerMod(gameDir);
        syncSpecialServerToProfiles();
        Path sourceSkin = skinFile();
        Path targetSkin = gameDir.resolve("skins").resolve("local.png");
        if (Files.isRegularFile(sourceSkin)) {
            Files.createDirectories(targetSkin.getParent());
            if (!sourceSkin.toAbsolutePath().normalize().equals(targetSkin.toAbsolutePath().normalize())) {
                Files.copy(sourceSkin, targetSkin, StandardCopyOption.REPLACE_EXISTING);
            }
        } else {
            Files.deleteIfExists(targetSkin);
        }
        Files.writeString(gameDir.resolve("skin_model.txt"), slimModel ? "SLIM" : "WIDE", StandardCharsets.UTF_8);

        String json = Files.readString(gameDataRoot.resolve("26.1").resolve("26.1.json"), StandardCharsets.UTF_8);
        String mainClass = "net.minecraft.client.main.Main";
        String versionName = "26.1";
        List<String> classpath = new ArrayList<>();
        classpath.add(overlayJar.toString());
        if (fabricEnabled) {
            ensureFabricLibraries();
            try {
                int fixedDependencies = autoResolveMissingModDependencies();
                if (fixedDependencies > 0 && frame != null) {
                    SwingUtilities.invokeLater(() -> {
                        scanMods();
                        updateSpecialServerStateLabel();
                    });
                }
            } catch (IOException depEx) {
                throw new IOException("Eksik kütüphane otomatik indirilemedi: " + depEx.getMessage(), depEx);
            }
            mainClass = fabricProfileValue("mainClass", "net.fabricmc.loader.impl.launch.knot.KnotClient");
            versionName = fabricProfileValue("id", "fabric-loader-0.20.1-26.1");
            Path fabDir = fabricLibrariesDir();
            if (Files.isDirectory(fabDir)) {
                try (Stream<Path> stream = Files.walk(fabDir)) {
                    stream.filter(p -> Files.isRegularFile(p) && p.toString().toLowerCase().endsWith(".jar"))
                        .sorted()
                        .forEach(p -> classpath.add(p.toString()));
                }
            }
        } else {
            Matcher mainMatcher = Pattern.compile("\"mainClass\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
            if (mainMatcher.find()) {
                mainClass = mainMatcher.group(1);
            }
        }
        String assetIndex = "30";
        Matcher m = Pattern.compile("\"assetIndex\"\\s*:\\s*\\{[^}]*?\"id\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        if (m.find()) {
            assetIndex = m.group(1);
        }
        if (Files.isDirectory(librariesDir)) {
            try (Stream<Path> stream = Files.walk(librariesDir)) {
                stream.filter(p -> Files.isRegularFile(p) && p.toString().toLowerCase().endsWith(".jar"))
                    .sorted()
                    .forEach(p -> classpath.add(p.toString()));
            }
        }
        classpath.add(unsignedJar.toString());
        Files.createDirectories(activeModsDir());

        String username = isValidName(currentUsername) ? currentUsername : readUsername();
        try {
            Files.createDirectories(runDir);
            Files.writeString(usernameFile(), username, StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }

        Path javaExe = Paths.get(System.getProperty("java.home"), "bin", "java.exe");
        int ram = Math.max(1024, Math.min(32768, ramMb));
        int minRam = Math.min(1024, ram);
        List<String> command = new ArrayList<>();
        command.add(javaExe.toString());
        command.add("-Xms" + minRam + "M");
        command.add("-Xmx" + ram + "M");
        command.add("-XX:+UseG1GC");
        command.add("--sun-misc-unsafe-memory-access=allow");
        command.add("--enable-native-access=ALL-UNNAMED");
        if (fabricEnabled) {
            command.add("-XX:+UnlockDiagnosticVMOptions");
            command.add("-XX:-UseBASE64Intrinsics");
            command.add("-DFabricMcEmu= net.minecraft.client.main.Main ");
        }
        command.add("-Djava.library.path=" + nativesDir);
        command.add("-Djna.tmpdir=" + nativesDir);
        command.add("-Dorg.lwjgl.system.SharedLibraryExtractPath=" + nativesDir);
        command.add("-Dio.netty.native.workdir=" + nativesDir);
        command.add("-Dminecraft.launcher.brand=judycraft");
        command.add("-Dminecraft.launcher.version=1.0");
        command.add("-cp");
        command.add(String.join(File.pathSeparator, classpath));
        command.add(mainClass);
        command.add("--username");
        command.add(username);
        command.add("--version");
        command.add(versionName);
        command.add("--gameDir");
        command.add(gameDir.toString());
        command.add("--assetsDir");
        command.add(assetsDir.toString());
        command.add("--assetIndex");
        command.add(assetIndex);
        command.add("--accessToken");
        command.add("0");
        command.add("--clientId");
        command.add("");
        command.add("--xuid");
        command.add("");
        command.add("--versionType");
        command.add("release");
        if (customResolution) {
            command.add("--width");
            command.add(String.valueOf(width));
            command.add("--height");
            command.add(String.valueOf(height));
        }

        Files.createDirectories(runDir);
        Files.createDirectories(logFile.getParent());
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(gameDir.toFile());
        builder.redirectErrorStream(true);
        builder.redirectOutput(logFile.toFile());
        return builder.start();
    }

    private static void ensureUnsignedJar(Path originalJar, Path overlayJar, Path unsignedJar) throws IOException {
        String stamp = "o:" + Files.getLastModifiedTime(overlayJar).toMillis() + ":" + Files.size(overlayJar)
            + ":g:" + Files.getLastModifiedTime(originalJar).toMillis() + ":" + Files.size(originalJar);
        if (Files.isRegularFile(unsignedJar)) {
            try (ZipFile existing = new ZipFile(unsignedJar.toFile())) {
                ZipEntry marker = existing.getEntry("META-INF/judycraft-overlay.txt");
                if (marker != null) {
                    try (InputStream in = existing.getInputStream(marker)) {
                        if (stamp.equals(new String(in.readAllBytes(), StandardCharsets.UTF_8).trim())) {
                            return;
                        }
                    }
                }
            } catch (IOException ignored) {
            }
        }
        Map<String, byte[]> overlayEntries = new LinkedHashMap<>();
        try (ZipFile overlayZip = new ZipFile(overlayJar.toFile())) {
            Enumeration<? extends ZipEntry> entries = overlayZip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();
                if (entry.isDirectory() || name.startsWith("META-INF/")) {
                    continue;
                }
                try (InputStream in = overlayZip.getInputStream(entry)) {
                    overlayEntries.put(name, in.readAllBytes());
                }
            }
        }
        Files.createDirectories(unsignedJar.getParent());
        try (ZipFile zip = new ZipFile(originalJar.toFile());
             OutputStream out = Files.newOutputStream(unsignedJar);
             ZipOutputStream zout = new ZipOutputStream(out)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();
                if (overlayEntries.containsKey(name)) {
                    continue;
                }
                if (name.startsWith("META-INF/") && (name.endsWith(".SF") || name.endsWith(".RSA") || name.endsWith(".DSA"))) {
                    continue;
                }
                if (name.equals("META-INF/judycraft-overlay.txt")) {
                    continue;
                }
                zout.putNextEntry(new ZipEntry(name));
                if (!entry.isDirectory()) {
                    try (InputStream in = zip.getInputStream(entry)) {
                        in.transferTo(zout);
                    }
                }
                zout.closeEntry();
            }
            for (Map.Entry<String, byte[]> overlay : overlayEntries.entrySet()) {
                zout.putNextEntry(new ZipEntry(overlay.getKey()));
                zout.write(overlay.getValue());
                zout.closeEntry();
            }
            zout.putNextEntry(new ZipEntry("META-INF/judycraft-overlay.txt"));
            zout.write(stamp.getBytes(StandardCharsets.UTF_8));
            zout.closeEntry();
        }
    }

    private static void extractNatives(Path nativesDir) throws IOException {
        Files.createDirectories(nativesDir);
        if (!Files.isDirectory(librariesDir)) {
            return;
        }
        List<Path> nativeJars;
        try (Stream<Path> stream = Files.walk(librariesDir)) {
            nativeJars = stream
                .filter(p -> Files.isRegularFile(p))
                .filter(p -> {
                    String name = p.getFileName().toString();
                    return name.contains("natives-windows")
                        && !name.contains("arm64")
                        && !name.contains("x86")
                        && name.endsWith(".jar");
                })
                .sorted(Comparator.comparing(Path::toString))
                .toList();
        }
        for (Path jar : nativeJars) {
            try (ZipFile zip = new ZipFile(jar.toFile())) {
                Enumeration<? extends ZipEntry> entries = zip.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    if (entry.isDirectory()) {
                        continue;
                    }
                    String name = entry.getName();
                    if (!name.toLowerCase().endsWith(".dll")) {
                        continue;
                    }
                    Path target = nativesDir.resolve(Paths.get(name).getFileName().toString());
                    try (InputStream in = zip.getInputStream(entry)) {
                        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
        }
    }

    private static class LauncherPanel extends JPanel {
        private final List<BufferedImage> backgrounds = new ArrayList<>();
        private final Timer timer;
        private long startNanos = System.nanoTime();

        LauncherPanel() {
            setOpaque(true);
            Path bgDir = gameDataRoot.resolve("assets-26.1").resolve("minecraft").resolve("textures").resolve("gui").resolve("title").resolve("background");
            for (int i = 0; i < 4; i++) {
                try {
                    Path path = bgDir.resolve("panorama_" + i + ".png");
                    if (Files.isRegularFile(path)) {
                        BufferedImage image = ImageIO.read(path.toFile());
                        if (image != null) {
                            backgrounds.add(image);
                        }
                    }
                } catch (IOException ignored) {
                }
            }
            timer = new Timer(50, e -> repaint());
        }

        void startAnimation() {
            startNanos = System.nanoTime();
            if (!timer.isRunning()) {
                timer.start();
            }
        }

        void stopAnimation() {
            timer.stop();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int w = getWidth();
            int h = getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (backgrounds.isEmpty()) {
                g2.setPaint(new GradientPaint(0, 0, new Color(18, 25, 36), w, h, new Color(8, 11, 16)));
                g2.fillRect(0, 0, w, h);
            } else {
                long elapsed = (System.nanoTime() - startNanos) / 1_000_000L;
                long cycle = 14000L;
                int index = (int) (elapsed / cycle) % backgrounds.size();
                int next = (index + 1) % backgrounds.size();
                long within = elapsed % cycle;
                float nextAlpha = within > cycle - 1600L ? (within - (cycle - 1600L)) / 1600.0F : 0.0F;
                int pan = (int) (Math.sin(elapsed / 16000.0) * 16.0);
                drawCover(g2, backgrounds.get(index), w, h, pan);
                if (nextAlpha > 0.0F && backgrounds.size() > 1) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1.0F, nextAlpha)));
                    drawCover(g2, backgrounds.get(next), w, h, pan);
                    g2.setComposite(AlphaComposite.SrcOver);
                }
            }

            g2.setPaint(new GradientPaint(0, 0, new Color(7, 10, 15, 205), w, h, new Color(7, 10, 15, 95)));
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 60), 0, h * 0.55F, new Color(0, 0, 0, 130)));
            g2.fillRect(0, 0, w, h);

            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Font titleFont = displayFont(Font.BOLD, 32);
            g2.setFont(titleFont);
            g2.setColor(new Color(0, 0, 0, 150));
            g2.drawString("JUDYCRAFT", 34, 50);
            g2.setColor(Color.WHITE);
            g2.drawString("JUDYCRAFT", 32, 48);

            g2.setColor(ACCENT);
            g2.fillRoundRect(32, 56, 44, 3, 3, 3);

            g2.setFont(uiFont(Font.BOLD, 12));
            g2.setColor(TEXT_DIM);
            g2.drawString("26.1  •  Yerel Launcher  •  Çevrimdışı mod", 88, 64);

            g2.setColor(new Color(255, 255, 255, 22));
            g2.fillRect(28, 110, w - 56, 1);
            g2.fillRect(28, 552, w - 56, 1);
            g2.dispose();
        }

        private void drawCover(Graphics2D g2, BufferedImage image, int w, int h, int pan) {
            double scale = Math.max(w / (double) image.getWidth(), h / (double) image.getHeight());
            int dw = (int) Math.ceil(image.getWidth() * scale) + 4;
            int dh = (int) Math.ceil(image.getHeight() * scale) + 4;
            int dx = (w - dw) / 2 + pan;
            int dy = (h - dh) / 2;
            g2.drawImage(image, dx, dy, dw, dh, null);
        }
    }

    private static class ServerCoverPanel extends JPanel {
        ServerCoverPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            java.awt.geom.RoundRectangle2D shape = new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 10, 10);
            g2.setColor(new Color(18, 22, 30, 235));
            g2.fill(shape);
            if (serverCover != null) {
                java.awt.Shape oldClip = g2.getClip();
                g2.clip(shape);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                double scale = Math.max(w / (double) serverCover.getWidth(), h / (double) serverCover.getHeight());
                int dw = (int) Math.ceil(serverCover.getWidth() * scale);
                int dh = (int) Math.ceil(serverCover.getHeight() * scale);
                g2.drawImage(serverCover, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
                g2.setClip(oldClip);
            }
            g2.setColor(new Color(255, 255, 255, 44));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(shape);
            g2.dispose();
        }
    }

    private static class CardPanel extends JPanel {
        private final int radius;

        CardPanel(int radius) {
            super(null);
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(14, 17, 23, 192));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(new Color(255, 255, 255, 26));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
        }
    }

    private static class HeadPanel extends JPanel {
        private BufferedImage skin;

        HeadPanel(BufferedImage skin) {
            this.skin = skin;
            setOpaque(false);
        }

        void setSkin(BufferedImage skin) {
            this.skin = skin;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int size = Math.max(8, Math.min(getWidth(), getHeight()));
            g2.setColor(new Color(255, 255, 255, 34));
            g2.fillRoundRect(0, 0, size, size, 8, 8);
            if (skin != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                drawRegion(g2, skin, 8, 8, 8, 8, 0, 0, size, size);
                if (skin.getHeight() >= 64 && skin.getWidth() >= 64) {
                    drawRegion(g2, skin, 40, 8, 8, 8, 0, 0, size, size);
                }
            } else {
                g2.setColor(new Color(70, 78, 92));
                g2.fillRoundRect(0, 0, size, size, 8, 8);
            }
            g2.setColor(new Color(255, 255, 255, 44));
            g2.drawRoundRect(0, 0, size - 1, size - 1, 8, 8);
            g2.dispose();
        }
    }

    private static class PlayerPreviewPanel extends JPanel {
        private BufferedImage skin;
        private boolean slim;

        PlayerPreviewPanel() {
            setOpaque(false);
        }

        void setSkin(BufferedImage skin, boolean slim) {
            this.skin = skin;
            this.slim = slim;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(255, 255, 255, 18));
            g2.fillRoundRect(0, 0, w, h, 12, 12);
            g2.setColor(new Color(255, 255, 255, 34));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);

            if (skin != null) {
                BufferedImage body = buildFrontView(skin, slim);
                if (body != null) {
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                    int scale = Math.max(4, Math.min(w / 16, Math.max(1, (h - 24) / 32)));
                    int dw = body.getWidth() * scale;
                    int dh = body.getHeight() * scale;
                    int dx = (w - dw) / 2;
                    int dy = Math.max(6, (h - dh) / 2 - 2);
                    g2.setColor(new Color(0, 0, 0, 70));
                    g2.fillOval(w / 2 - Math.max(24, dw / 2), dy + dh - 4, Math.max(48, dw), 10);
                    g2.drawImage(body, dx, dy, dw, dh, null);
                }
            } else {
                g2.setColor(new Color(150, 158, 172));
                g2.setFont(uiFont(Font.PLAIN, 11));
                FontMetrics fm = g2.getFontMetrics();
                String msg = "Önizleme yok";
                g2.drawString(msg, Math.max(4, (w - fm.stringWidth(msg)) / 2), h / 2);
            }
            g2.dispose();
        }

        private static BufferedImage buildFrontView(BufferedImage skin, boolean slim) {
            try {
                BufferedImage canvas = new BufferedImage(16, 32, BufferedImage.TYPE_INT_ARGB);
                Graphics2D c = canvas.createGraphics();
                c.setComposite(AlphaComposite.SrcOver);
                int armW = slim ? 3 : 4;
                int leftArmX = slim ? 1 : 0;
                int rightArmX = slim ? 12 : 12;
                boolean modern = skin.getHeight() >= 64;

                // Bacaklar
                drawRegion(c, skin, 4, 20, 4, 12, 4, 20, 4, 12);
                if (modern) {
                    drawRegion(c, skin, 20, 52, 4, 12, 8, 20, 4, 12);
                } else {
                    drawRegion(c, skin, 4, 20, 4, 12, 8, 20, 4, 12);
                }
                // Govde
                drawRegion(c, skin, 20, 20, 8, 12, 4, 8, 8, 12);
                // Kollar
                drawRegion(c, skin, 44, 20, armW, 12, leftArmX, 8, armW, 12);
                if (modern) {
                    drawRegion(c, skin, 36, 52, armW, 12, rightArmX, 8, armW, 12);
                } else {
                    drawRegion(c, skin, 44, 20, armW, 12, rightArmX, 8, armW, 12);
                }
                // Kafa ve sapka katmani
                drawRegion(c, skin, 8, 8, 8, 8, 4, 0, 8, 8);
                drawRegion(c, skin, 40, 8, 8, 8, 4, 0, 8, 8);
                c.dispose();
                return canvas;
            } catch (Exception e) {
                return null;
            }
        }

        private static void drawRegion(Graphics2D g, BufferedImage skin, int sx, int sy, int sw, int sh, int dx, int dy, int dw, int dh) {
            if (sx < 0 || sy < 0 || sx + sw > skin.getWidth() || sy + sh > skin.getHeight()) {
                return;
            }
            g.drawImage(skin, dx, dy, dx + dw, dy + dh, sx, sy, sx + sw, sy + sh, null);
        }
    }

    private static void drawRegion(Graphics2D g, BufferedImage skin, int sx, int sy, int sw, int sh, int dx, int dy, int dw, int dh) {
        if (sx < 0 || sy < 0 || sx + sw > skin.getWidth() || sy + sh > skin.getHeight()) {
            return;
        }
        g.drawImage(skin, dx, dy, dx + dw, dy + dh, sx, sy, sx + sw, sy + sh, null);
    }

    private static String formatDownloads(long value) {
        if (value >= 1_000_000L) {
            return String.format(Locale.ROOT, "%.1fM", value / 1_000_000.0);
        }
        if (value >= 1_000L) {
            return String.format(Locale.ROOT, "%.1fK", value / 1_000.0);
        }
        return String.valueOf(value);
    }

    private static final class MiniJson {
        private final String s;
        private int i;

        private MiniJson(String s) {
            this.s = s;
        }

        static Object parse(String text) {
            MiniJson p = new MiniJson(text);
            p.ws();
            return p.value();
        }

        private void ws() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
                i++;
            }
        }

        private Object value() {
            ws();
            if (i >= s.length()) {
                throw new IllegalArgumentException("JSON bitti");
            }
            char c = s.charAt(i);
            if (c == '{') {
                return object();
            }
            if (c == '[') {
                return array();
            }
            if (c == '"') {
                return string();
            }
            if (c == 't') {
                i += 4;
                return Boolean.TRUE;
            }
            if (c == 'f') {
                i += 5;
                return Boolean.FALSE;
            }
            if (c == 'n') {
                i += 4;
                return null;
            }
            return number();
        }

        private Map<String, Object> object() {
            Map<String, Object> map = new LinkedHashMap<>();
            i++;
            ws();
            if (i < s.length() && s.charAt(i) == '}') {
                i++;
                return map;
            }
            while (true) {
                ws();
                String key = string();
                ws();
                if (i >= s.length() || s.charAt(i) != ':') {
                    throw new IllegalArgumentException("JSON: ':' bekleniyordu");
                }
                i++;
                map.put(key, value());
                ws();
                if (i >= s.length()) {
                    throw new IllegalArgumentException("JSON: '}' bekleniyordu");
                }
                char c = s.charAt(i++);
                if (c == '}') {
                    break;
                }
                if (c != ',') {
                    throw new IllegalArgumentException("JSON: ',' bekleniyordu");
                }
            }
            return map;
        }

        private List<Object> array() {
            List<Object> list = new ArrayList<>();
            i++;
            ws();
            if (i < s.length() && s.charAt(i) == ']') {
                i++;
                return list;
            }
            while (true) {
                list.add(value());
                ws();
                if (i >= s.length()) {
                    throw new IllegalArgumentException("JSON: ']' bekleniyordu");
                }
                char c = s.charAt(i++);
                if (c == ']') {
                    break;
                }
                if (c != ',') {
                    throw new IllegalArgumentException("JSON: ',' bekleniyordu");
                }
            }
            return list;
        }

        private String string() {
            if (i >= s.length() || s.charAt(i) != '"') {
                throw new IllegalArgumentException("JSON: string bekleniyordu");
            }
            i++;
            StringBuilder sb = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (i >= s.length()) {
                        break;
                    }
                    char e = s.charAt(i++);
                    switch (e) {
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'u' -> {
                            if (i + 4 <= s.length()) {
                                sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                                i += 4;
                            }
                        }
                        default -> sb.append(e);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("JSON: string kapanmadı");
        }

        private Object number() {
            int start = i;
            while (i < s.length() && "-+.eE0123456789".indexOf(s.charAt(i)) >= 0) {
                i++;
            }
            String n = s.substring(start, i);
            if (n.isEmpty()) {
                throw new IllegalArgumentException("JSON: sayı bekleniyordu");
            }
            if (n.contains(".") || n.contains("e") || n.contains("E")) {
                return Double.parseDouble(n);
            }
            return Long.parseLong(n);
        }
    }

    private static final Map<String, BufferedImage> MOD_ICON_CACHE = new ConcurrentHashMap<>();
    private static final Set<String> MOD_ICON_FAILED = ConcurrentHashMap.newKeySet();
    private static final ExecutorService MOD_ICON_POOL = Executors.newFixedThreadPool(3, r -> {
        Thread t = new Thread(r, "Judycraft-ModIcons");
        t.setDaemon(true);
        return t;
    });
    private static final String[][] MOD_CATEGORIES = {
        {"Tümü", ""},
        {"Performans", "optimization"},
        {"Yardımcı", "utility"},
        {"Görsel", "decoration"},
        {"Dünya", "worldgen"},
        {"Yaratıklar", "mobs"},
        {"Büyü", "magic"},
        {"Teknoloji", "technology"}
    };
    private static final String[] MOD_SORT_KEYS = {"relevance", "downloads", "newest", "updated"};
    private static final String[] MOD_SORT_LABELS = {"İlgi", "İndirme", "Yeni", "Güncel"};
    private static final Color[] MOD_TILE_COLORS = {
        new Color(56, 96, 74), new Color(58, 84, 122), new Color(98, 70, 118),
        new Color(118, 84, 56), new Color(54, 100, 104), new Color(108, 62, 70)
    };

    private static BufferedImage fetchImage(String url) throws IOException {
        HttpURLConnection connection = openConnection(url, 6000, 8000);
        connection.setRequestProperty("Accept", "image/*");
        int code = connection.getResponseCode();
        if (code < 200 || code >= 300) {
            throw new IOException("HTTP " + code);
        }
        try (InputStream in = connection.getInputStream()) {
            return ImageIO.read(in);
        }
    }

    private static class SearchHit {
        final String projectId;
        final String title;
        final String description;
        final String author;
        final long downloads;
        final String iconUrl;

        SearchHit(String projectId, String title, String description, String author, long downloads, String iconUrl) {
            this.projectId = projectId;
            this.title = title;
            this.description = description;
            this.author = author;
            this.downloads = downloads;
            this.iconUrl = iconUrl == null ? "" : iconUrl;
        }
    }

    private static class FilterChip extends JComponent {
        private final String text;
        private final Runnable onClick;
        private boolean selected;
        private boolean hovered;

        FilterChip(String text, Runnable onClick) {
            this.text = text;
            this.onClick = onClick;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(uiFont(Font.BOLD, 11));
            FontMetrics fm = getFontMetrics(getFont());
            setPreferredSize(new Dimension(fm.stringWidth(text) + 24, 28));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    playClickSound();
                    onClick.run();
                }
            });
        }

        void setSelected(boolean value) {
            if (selected != value) {
                selected = value;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(selected ? new Color(40, 74, 52, 245) : (hovered ? new Color(47, 53, 66, 240) : new Color(26, 31, 42, 235)));
            g2.fillRoundRect(0, 0, w, h, 14, 14);
            g2.setColor(selected ? new Color(104, 204, 124, 200) : new Color(255, 255, 255, 30));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
            g2.setFont(getFont());
            drawCenteredText(g2, text, w, h, 0, selected ? Color.WHITE : new Color(196, 204, 218), false);
            g2.dispose();
        }
    }

    private static class StoreSkin {
        final String id;
        final String shortId;
        final String name;
        final String texture;
        boolean downloading;

        StoreSkin(String id, String shortId, String name, String texture) {
            this.id = id;
            this.shortId = shortId;
            this.name = name;
            this.texture = texture;
        }
    }

    private static class LibrarySkin {
        final String id;
        final String name;
        final String variant;
        final BufferedImage image;

        LibrarySkin(String id, String name, String variant, BufferedImage image) {
            this.id = id;
            this.name = name;
            this.variant = variant;
            this.image = image;
        }
    }

    private static class SkinStoreGrid extends JPanel {
        private static final int COLS = 5;
        private static final int CARD_W = 144;
        private static final int CARD_H = 160;
        private static final int GAP_X = 12;
        private static final int GAP_Y = 12;
        private static final int PAD = 4;
        private int hover = -1;

        SkinStoreGrid() {
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int idx = indexAt(e.getX(), e.getY());
                    if (idx >= 0) {
                        playClickSound();
                        handleStoreCardClick(storeSkins.get(idx));
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (hover != -1) {
                        hover = -1;
                        repaint();
                    }
                }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int idx = indexAt(e.getX(), e.getY());
                    if (idx != hover) {
                        hover = idx;
                        repaint();
                    }
                }
            });
        }

        void updateItems() {
            int rows = Math.max(1, (storeSkins.size() + COLS - 1) / COLS);
            int h = PAD * 2 + rows * CARD_H + Math.max(0, rows - 1) * GAP_Y;
            setPreferredSize(new Dimension(788, Math.max(326, h)));
            revalidate();
            repaint();
        }

        private int gridStartX() {
            int gridW = COLS * CARD_W + (COLS - 1) * GAP_X;
            return Math.max(PAD, (getWidth() - gridW) / 2);
        }

        private int indexAt(int px, int py) {
            int x = px - gridStartX();
            int y = py - PAD;
            if (x < 0 || y < 0) {
                return -1;
            }
            int col = x / (CARD_W + GAP_X);
            int row = y / (CARD_H + GAP_Y);
            if (col >= COLS) {
                return -1;
            }
            if (x - col * (CARD_W + GAP_X) > CARD_W || y - row * (CARD_H + GAP_Y) > CARD_H) {
                return -1;
            }
            int idx = row * COLS + col;
            return idx < storeSkins.size() ? idx : -1;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.clip(getVisibleRect());
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (storeSkins.isEmpty()) {
                g2.setFont(uiFont(Font.PLAIN, 12));
                g2.setColor(new Color(160, 169, 184));
                String msg;
                if (storeLoading || !storeLoadedOnce) {
                    msg = storeQuery.isEmpty() ? "Önerilen skinler yükleniyor..." : "\"" + storeQuery + "\" aranıyor...";
                } else if (storeQuery.isEmpty()) {
                    msg = "Skin bulunamadı. Yenile'ye bas.";
                } else {
                    msg = "\"" + storeQuery + "\" için sonuç bulunamadı. Başka bir kelime dene.";
                }
                g2.drawString(msg, 12, 34);
                g2.dispose();
                return;
            }
            ensureLibraryLoaded();
            int startX = gridStartX();
            for (int i = 0; i < storeSkins.size(); i++) {
                StoreSkin item = storeSkins.get(i);
                int col = i % COLS;
                int row = i / COLS;
                int x = startX + col * (CARD_W + GAP_X);
                int y = PAD + row * (CARD_H + GAP_Y);
                LibrarySkin lib = findLibrarySkin(item.id);
                boolean active = lib != null && isActiveLibrarySkin(lib.id);
                String footer;
                Color bg;
                Color fg;
                if (item.downloading) {
                    footer = "İndiriliyor...";
                    bg = new Color(58, 68, 88, 230);
                    fg = new Color(206, 214, 226);
                } else if (active) {
                    footer = "Kullanılıyor";
                    bg = new Color(38, 76, 52, 238);
                    fg = new Color(182, 236, 196);
                } else if (lib != null) {
                    footer = "Kullan";
                    bg = new Color(52, 92, 132, 238);
                    fg = Color.WHITE;
                } else {
                    footer = "İndir";
                    bg = new Color(46, 96, 62, 238);
                    fg = Color.WHITE;
                }
                boolean slim = lib != null && "slim".equalsIgnoreCase(lib.variant);
                paintSkinCard(g2, x, y, CARD_W, CARD_H, STORE_SKIN_IMAGES.get(item.texture), slim, displayStoreName(item), footer, bg, fg, i == hover);
            }
            g2.dispose();
        }
    }

    private static class SkinLibraryGrid extends JPanel {
        private static final int COLS = 4;
        private static final int CARD_W = 136;
        private static final int CARD_H = 160;
        private static final int GAP_X = 12;
        private static final int GAP_Y = 12;
        private static final int PAD = 4;
        private int hover = -1;
        private Runnable onChange;

        SkinLibraryGrid() {
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int idx = indexAt(e.getX(), e.getY());
                    if (idx >= 0 && idx < librarySkins.size()) {
                        playClickSound();
                        if (deleteRect(idx).contains(e.getX(), e.getY())) {
                            LibrarySkin entry = librarySkins.get(idx);
                            int answer = JOptionPane.showConfirmDialog(
                                SwingUtilities.getWindowAncestor(SkinLibraryGrid.this),
                                "\"" + entry.name + "\" kütüphaneden silinsin mi?",
                                "Skin Sil",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.QUESTION_MESSAGE
                            );
                            if (answer != JOptionPane.YES_OPTION) {
                                return;
                            }
                            removeLibrarySkin(entry);
                            hover = -1;
                            updateItems();
                            if (onChange != null) {
                                onChange.run();
                            }
                            return;
                        }
                        applyLibrarySkin(librarySkins.get(idx));
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (hover != -1) {
                        hover = -1;
                        repaint();
                    }
                }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int idx = indexAt(e.getX(), e.getY());
                    if (idx != hover) {
                        hover = idx;
                        repaint();
                    }
                }
            });
        }

        void updateItems() {
            int rows = Math.max(1, (librarySkins.size() + COLS - 1) / COLS);
            int h = PAD * 2 + rows * CARD_H + Math.max(0, rows - 1) * GAP_Y;
            setPreferredSize(new Dimension(580, Math.max(380, h)));
            revalidate();
            repaint();
        }

        void setOnChange(Runnable listener) {
            this.onChange = listener;
        }

        private java.awt.Rectangle deleteRect(int idx) {
            int col = idx % COLS;
            int row = idx / COLS;
            int x = gridStartX() + col * (CARD_W + GAP_X);
            int y = PAD + row * (CARD_H + GAP_Y);
            return new java.awt.Rectangle(x + CARD_W - 27, y + 6, 21, 21);
        }

        private int gridStartX() {
            int gridW = COLS * CARD_W + (COLS - 1) * GAP_X;
            return Math.max(PAD, (getWidth() - gridW) / 2);
        }

        private int indexAt(int px, int py) {
            int x = px - gridStartX();
            int y = py - PAD;
            if (x < 0 || y < 0) {
                return -1;
            }
            int col = x / (CARD_W + GAP_X);
            int row = y / (CARD_H + GAP_Y);
            if (col >= COLS) {
                return -1;
            }
            if (x - col * (CARD_W + GAP_X) > CARD_W || y - row * (CARD_H + GAP_Y) > CARD_H) {
                return -1;
            }
            int idx = row * COLS + col;
            return idx < librarySkins.size() ? idx : -1;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.clip(getVisibleRect());
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (librarySkins.isEmpty()) {
                g2.setFont(uiFont(Font.PLAIN, 12));
                g2.setColor(new Color(160, 169, 184));
                g2.drawString("Kütüphane boş. Skin sekmesinden beğendiğin skinleri indir.", 12, 34);
                g2.dispose();
                return;
            }
            int startX = gridStartX();
            for (int i = 0; i < librarySkins.size(); i++) {
                LibrarySkin entry = librarySkins.get(i);
                int col = i % COLS;
                int row = i / COLS;
                int x = startX + col * (CARD_W + GAP_X);
                int y = PAD + row * (CARD_H + GAP_Y);
                boolean active = isActiveLibrarySkin(entry.id);
                String footer = active ? "Kullanılıyor" : "Kullan";
                Color bg = active ? new Color(38, 76, 52, 238) : new Color(46, 96, 62, 238);
                Color fg = active ? new Color(182, 236, 196) : Color.WHITE;
                paintSkinCard(g2, x, y, CARD_W, CARD_H, entry.image, "slim".equalsIgnoreCase(entry.variant), entry.name, footer, bg, fg, i == hover);
                java.awt.Rectangle del = deleteRect(i);
                g2.setColor(i == hover ? new Color(178, 58, 58, 245) : new Color(64, 34, 38, 235));
                g2.fillRoundRect(del.x, del.y, del.width, del.height, 7, 7);
                g2.setColor(new Color(255, 190, 190, 180));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(del.x, del.y, del.width - 1, del.height - 1, 7, 7);
                g2.setFont(uiFont(Font.BOLD, 11));
                FontMetrics fmX = g2.getFontMetrics();
                g2.setColor(new Color(255, 224, 224));
                g2.drawString("X", del.x + (del.width - fmX.stringWidth("X")) / 2, del.y + (del.height - fmX.getHeight()) / 2 + fmX.getAscent());
            }
            g2.dispose();
        }
    }

    private static class SkinLibraryDialog extends JDialog {
        private final SkinLibraryGrid grid;
        private final JLabel info;

        SkinLibraryDialog(JFrame owner) {
            super(owner, "Skin Kütüphanesi", true);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            DialogBg panel = new DialogBg();
            panel.setLayout(null);
            panel.setPreferredSize(new Dimension(640, 530));

            JLabel title = new JLabel("SKİN KÜTÜPHANESİ");
            title.setForeground(Color.WHITE);
            title.setFont(displayFont(Font.BOLD, 17));
            title.setBounds(24, 18, 420, 24);
            panel.add(title);

            info = new JLabel();
            info.setForeground(TEXT_DIM);
            info.setFont(uiFont(Font.PLAIN, 11));
            info.setBounds(24, 46, 592, 16);
            panel.add(info);

            grid = new SkinLibraryGrid();
            grid.setOnChange(this::updateInfo);
            grid.updateItems();
            updateInfo();
            JScrollPane scroll = new JScrollPane(grid, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.setBounds(24, 72, 592, 380);
            scroll.setOpaque(false);
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.getViewport().setOpaque(false);
            scroll.getViewport().setBackground(new Color(0, 0, 0, 0));
            scroll.getVerticalScrollBar().setUnitIncrement(48);
            scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
            panel.add(scroll);

            FlatButton closeButton = new FlatButton("Kapat", new Color(34, 38, 48, 235), new Color(47, 53, 66, 245), new Color(26, 29, 36, 245), Color.WHITE, 10);
            closeButton.setFont(uiFont(Font.BOLD, 13));
            closeButton.setBounds(456, 470, 160, 40);
            closeButton.addActionListener(e -> dispose());
            panel.add(closeButton);

            setContentPane(panel);
            pack();
            setResizable(false);
            setLocationRelativeTo(owner);
        }

        private void updateInfo() {
            if (librarySkins.isEmpty()) {
                info.setText("Kütüphane boş. Skin sekmesinden beğendiğin skinleri indir.");
            } else {
                info.setText(librarySkins.size() + " skin kütüphanede • tıkla ve hemen uygula • köşedeki X ile sil");
            }
        }
    }

    private static class DialogBg extends JPanel {
        DialogBg() {
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, new Color(19, 25, 36), getWidth(), getHeight(), new Color(8, 11, 16)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    private static class ModBrowserDialog extends JDialog {
        private final DarkTextField searchField;
        private final JLabel dialogStatus;
        private final JLabel progressLabel;
        private final ResultsPanel resultsPanel;
        private final JScrollPane scrollPane;
        private final FlatButton searchButton;
        private final FlatButton downloadButton;
        private final FlatButton fabricApiButton;
        private final FlatButton sortButton;
        private final List<FilterChip> categoryChips = new ArrayList<>();
        private List<SearchHit> hits = new ArrayList<>();
        private int selectedIndex = -1;
        private boolean busy = false;
        private String activeCategory = "";
        private int sortIndex = 0;
        private String emptyText = "Mod adını yazıp Ara'ya bas veya boş bırakıp popüler modlara bak.";
        private final Set<String> installedProjects = ConcurrentHashMap.newKeySet();

        ModBrowserDialog(JFrame owner) {
            super(owner, "Mod Ara — Modrinth", true);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            DialogBg panel = new DialogBg();
            panel.setLayout(null);
            panel.setPreferredSize(new Dimension(640, 536));

            JLabel title = new JLabel("MODRİNTH MOD TARAYICISI");
            title.setForeground(Color.WHITE);
            title.setFont(displayFont(Font.BOLD, 17));
            title.setBounds(24, 18, 420, 24);
            panel.add(title);

            JLabel sub = new JLabel("26.1 • Fabric uyumlu modları ara, seç ve tek tıkla indir");
            sub.setForeground(TEXT_DIM);
            sub.setFont(uiFont(Font.PLAIN, 11));
            sub.setBounds(24, 44, 520, 16);
            panel.add(sub);

            searchField = new DarkTextField("");
            searchField.setHorizontalAlignment(JTextField.LEFT);
            searchField.setFont(uiFont(Font.PLAIN, 13));
            searchField.setBounds(24, 68, 438, 36);
            searchField.addActionListener(e -> doSearch());
            panel.add(searchField);

            searchButton = new FlatButton("Ara", new Color(44, 86, 128), new Color(56, 104, 152), new Color(35, 68, 102), Color.WHITE, 8);
            searchButton.setFont(uiFont(Font.BOLD, 13));
            searchButton.setBounds(470, 68, 146, 36);
            searchButton.addActionListener(e -> doSearch());
            panel.add(searchButton);

            dialogStatus = new JLabel("Bir mod adı yaz (ör. sodium, lithium, iris) ya da boş bırakıp popüler modlara bak");
            dialogStatus.setForeground(TEXT_DIM);
            dialogStatus.setFont(uiFont(Font.PLAIN, 11));
            dialogStatus.setBounds(24, 114, 424, 16);
            panel.add(dialogStatus);

            sortButton = new FlatButton("", new Color(44, 86, 128), new Color(56, 104, 152), new Color(35, 68, 102), Color.WHITE, 8);
            sortButton.setFont(uiFont(Font.BOLD, 11));
            sortButton.setBounds(456, 108, 160, 26);
            sortButton.setToolTipText("Sıralama: İlgi → İndirme → Yeni → Güncel");
            sortButton.addActionListener(e -> {
                sortIndex = (sortIndex + 1) % MOD_SORT_KEYS.length;
                updateSortButton();
                doSearch();
            });
            panel.add(sortButton);
            updateSortButton();

            for (String[] category : MOD_CATEGORIES) {
                FilterChip chip = new FilterChip(category[0], () -> {
                    if (busy) {
                        return;
                    }
                    activeCategory = category[1];
                    updateChipSelection();
                    doSearch();
                });
                categoryChips.add(chip);
                panel.add(chip);
            }
            int chipsTotal = 0;
            for (FilterChip chip : categoryChips) {
                chipsTotal += chip.getPreferredSize().width;
            }
            int chipGap = 6;
            if (chipsTotal + chipGap * (categoryChips.size() - 1) > 592) {
                chipGap = Math.max(2, (592 - chipsTotal) / Math.max(1, categoryChips.size() - 1));
            }
            int chipX = 24;
            for (FilterChip chip : categoryChips) {
                Dimension d = chip.getPreferredSize();
                chip.setBounds(chipX, 136, d.width, 28);
                chipX += d.width + chipGap;
            }
            updateChipSelection();

            resultsPanel = new ResultsPanel();
            scrollPane = new JScrollPane(resultsPanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scrollPane.setBounds(24, 172, 592, 268);
            scrollPane.setOpaque(false);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getViewport().setOpaque(false);
            scrollPane.getViewport().setBackground(new Color(0, 0, 0, 0));
            scrollPane.getVerticalScrollBar().setUnitIncrement(64);
            scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
            panel.add(scrollPane);

            progressLabel = new JLabel(" ");
            progressLabel.setForeground(new Color(160, 200, 172));
            progressLabel.setFont(uiFont(Font.PLAIN, 11));
            progressLabel.setBounds(24, 446, 592, 18);
            panel.add(progressLabel);

            downloadButton = new FlatButton("Seçili Modu İndir", new Color(72, 172, 92), new Color(88, 196, 110), new Color(54, 138, 72), Color.WHITE, 10);
            downloadButton.setFont(uiFont(Font.BOLD, 13));
            downloadButton.setBounds(24, 474, 186, 42);
            downloadButton.addActionListener(e -> downloadSelected());
            panel.add(downloadButton);

            fabricApiButton = new FlatButton("Fabric API Kur", new Color(44, 86, 128), new Color(56, 104, 152), new Color(35, 68, 102), Color.WHITE, 10);
            fabricApiButton.setFont(uiFont(Font.BOLD, 13));
            fabricApiButton.setBounds(220, 474, 150, 42);
            fabricApiButton.setToolTipText("Fabric API'yi indirir (çoğu mod için gerekli)");
            fabricApiButton.addActionListener(e -> installFabricApi());
            panel.add(fabricApiButton);

            FlatButton closeButton = new FlatButton("Kapat", new Color(34, 38, 48, 235), new Color(47, 53, 66, 245), new Color(26, 29, 36, 245), Color.WHITE, 10);
            closeButton.setFont(uiFont(Font.BOLD, 13));
            closeButton.setBounds(456, 474, 160, 42);
            closeButton.addActionListener(e -> dispose());
            panel.add(closeButton);

            setContentPane(panel);
            pack();
            setResizable(false);
            setLocationRelativeTo(owner);
            updateButtons();
            SwingUtilities.invokeLater(searchField::requestFocusInWindow);
            refreshInstalledProjects();
        }

        private void refreshInstalledProjects() {
            new Thread(() -> {
                Set<String> found = new HashSet<>(installedProjectFiles(true).keySet());
                SwingUtilities.invokeLater(() -> {
                    installedProjects.clear();
                    installedProjects.addAll(found);
                    resultsPanel.repaint();
                });
            }, "Judycraft-InstalledMods").start();
        }

        private void updateSortButton() {
            sortButton.setText("Sırala: " + MOD_SORT_LABELS[sortIndex]);
        }

        private void updateChipSelection() {
            for (int i = 0; i < categoryChips.size() && i < MOD_CATEGORIES.length; i++) {
                categoryChips.get(i).setSelected(MOD_CATEGORIES[i][1].equals(activeCategory));
            }
        }

        private void updateButtons() {
            downloadButton.setEnabled(!busy && selectedIndex >= 0 && selectedIndex < hits.size());
            fabricApiButton.setEnabled(!busy);
            searchButton.setEnabled(!busy);
            sortButton.setEnabled(!busy);
        }

        private void setBusy(boolean value) {
            busy = value;
            updateButtons();
        }

        private void doSearch() {
            if (busy) {
                return;
            }
            final String query = searchField.getText().trim();
            final String category = activeCategory;
            final String sortKey = MOD_SORT_KEYS[sortIndex];
            setBusy(true);
            dialogStatus.setText("Aranıyor...");
            progressLabel.setText(" ");
            new Thread(() -> {
                try {
                    String q = URLEncoder.encode(query, StandardCharsets.UTF_8).replace("+", "%20");
                    StringBuilder facetText = new StringBuilder("[[\"versions:26.1\"],[\"project_type:mod\"],[\"categories:fabric\"]");
                    if (!category.isEmpty()) {
                        facetText.append(",[\"categories:").append(category).append("\"]");
                    }
                    facetText.append("]");
                    String facets = URLEncoder.encode(facetText.toString(), StandardCharsets.UTF_8).replace("+", "%20");
                    String json = httpGet(MODRINTH_API + "/search?query=" + q + "&facets=" + facets + "&limit=20&index=" + sortKey);
                    Map<String, Object> root = asMap(MiniJson.parse(json));
                    List<SearchHit> found = new ArrayList<>();
                    long totalHits = 0;
                    if (root != null) {
                        totalHits = num(root, "total_hits");
                        for (Object o : asList(root.get("hits"))) {
                            Map<String, Object> hit = asMap(o);
                            if (hit == null) {
                                continue;
                            }
                            String projectId = str(hit, "project_id", "");
                            if (projectId.isEmpty()) {
                                continue;
                            }
                            found.add(new SearchHit(
                                projectId,
                                str(hit, "title", "?"),
                                str(hit, "description", "").replace('\n', ' '),
                                str(hit, "author", ""),
                                num(hit, "downloads"),
                                str(hit, "icon_url", "")
                            ));
                        }
                    }
                    final long total = totalHits;
                    SwingUtilities.invokeLater(() -> {
                        hits = found;
                        selectedIndex = found.isEmpty() ? -1 : 0;
                        emptyText = found.isEmpty() ? "Sonuç bulunamadı. Farklı bir ad veya kategori dene." : "";
                        resultsPanel.updateHits(hits);
                        scrollPane.getViewport().setViewPosition(new Point(0, 0));
                        String prefix = query.isEmpty() ? "Popüler modlar" : total + " sonuç";
                        dialogStatus.setText(prefix + " • " + found.size() + " gösteriliyor");
                        setBusy(false);
                    });
                } catch (Throwable ex) {
                    SwingUtilities.invokeLater(() -> {
                        dialogStatus.setText("Arama başarısız");
                        progressLabel.setText("Hata: " + ex.getMessage());
                        setBusy(false);
                    });
                }
            }, "Judycraft-ModSearch").start();
        }

        private void downloadSelected() {
            if (busy || selectedIndex < 0 || selectedIndex >= hits.size()) {
                return;
            }
            final SearchHit hit = hits.get(selectedIndex);
            setBusy(true);
            progressLabel.setText("Hazırlanıyor...");
            new Thread(() -> {
                try {
                    Map<String, Path> files = installedProjectFiles();
                    Set<String> projects = new HashSet<>(files.keySet());
                    projects.remove(hit.projectId);
                    int count = installProject(hit.projectId, projects, files, 0, message -> SwingUtilities.invokeLater(() -> progressLabel.setText(message)));
                    SwingUtilities.invokeLater(() -> {
                        scanMods();
                        refreshInstalledProjects();
                        statusLabel.setText("Mod indirildi: " + hit.title);
                        progressLabel.setText(hit.title + " indirildi" + (count > 1 ? " (+" + (count - 1) + " bağımlılık)" : ""));
                        setBusy(false);
                    });
                } catch (Throwable ex) {
                    SwingUtilities.invokeLater(() -> {
                        progressLabel.setText("İndirilemedi: " + ex.getMessage());
                        setBusy(false);
                        JOptionPane.showMessageDialog(this, "Mod indirilemedi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
                    });
                }
            }, "Judycraft-ModInstall").start();
        }

        private void installFabricApi() {
            if (busy) {
                return;
            }
            setBusy(true);
            progressLabel.setText("Fabric API kontrol ediliyor...");
            new Thread(() -> {
                try {
                    Map<String, Path> files = installedProjectFiles();
                    Set<String> projects = new HashSet<>(files.keySet());
                    boolean already = projects.contains(FABRIC_API_PROJECT_ID);
                    int count = 0;
                    if (!already) {
                        count = installProject(FABRIC_API_PROJECT_ID, projects, files, 0, message -> SwingUtilities.invokeLater(() -> progressLabel.setText(message)));
                    }
                    final int installed = count;
                    SwingUtilities.invokeLater(() -> {
                        scanMods();
                        refreshInstalledProjects();
                        String message = installed == 0 ? "Fabric API zaten kurulu" : "Fabric API kuruldu";
                        progressLabel.setText(message);
                        statusLabel.setText(message);
                        setBusy(false);
                    });
                } catch (Throwable ex) {
                    SwingUtilities.invokeLater(() -> {
                        progressLabel.setText("Fabric API indirilemedi: " + ex.getMessage());
                        setBusy(false);
                        JOptionPane.showMessageDialog(this, "Fabric API indirilemedi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
                    });
                }
            }, "Judycraft-FabricAPI").start();
        }

        private class ResultsPanel extends JPanel {
            private static final int ROW_HEIGHT = 64;
            private static final int THUMB = 44;

            ResultsPanel() {
                setOpaque(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        int row = e.getY() / ROW_HEIGHT;
                        if (row >= 0 && row < hits.size()) {
                            selectedIndex = row;
                            repaint();
                            updateButtons();
                            if (e.getClickCount() == 2) {
                                downloadSelected();
                            }
                        }
                    }
                });
            }

            void updateHits(List<SearchHit> newHits) {
                setPreferredSize(new Dimension(560, Math.max(120, newHits.size() * ROW_HEIGHT)));
                revalidate();
                repaint();
                for (SearchHit hit : newHits) {
                    final String url = hit.iconUrl;
                    if (url.isEmpty() || MOD_ICON_CACHE.containsKey(url) || MOD_ICON_FAILED.contains(url)) {
                        continue;
                    }
                    final String fetchUrl = url.endsWith(".webp")
                        ? "https://wsrv.nl/?url=" + URLEncoder.encode(url, StandardCharsets.UTF_8).replace("+", "%20") + "&output=png&w=96&h=96"
                        : url;
                    MOD_ICON_POOL.execute(() -> {
                        try {
                            BufferedImage img = fetchImage(fetchUrl);
                            if (img != null && img.getWidth() > 0 && img.getHeight() > 0) {
                                if (MOD_ICON_CACHE.size() > 300) {
                                    MOD_ICON_CACHE.clear();
                                }
                                MOD_ICON_CACHE.put(url, img);
                                SwingUtilities.invokeLater(this::repaint);
                            } else {
                                MOD_ICON_FAILED.add(url);
                            }
                        } catch (Throwable ex) {
                            MOD_ICON_FAILED.add(url);
                        }
                    });
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.clip(getVisibleRect());
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth();
                if (hits.isEmpty()) {
                    g2.setFont(uiFont(Font.PLAIN, 12));
                    g2.setColor(new Color(160, 169, 184));
                    g2.drawString(emptyText, 10, 34);
                    g2.dispose();
                    return;
                }
                for (int i = 0; i < hits.size(); i++) {
                    SearchHit hit = hits.get(i);
                    int y = i * ROW_HEIGHT;
                    boolean selected = i == selectedIndex;
                    g2.setColor(selected ? new Color(34, 58, 42, 245) : new Color(255, 255, 255, 14));
                    g2.fillRoundRect(2, y + 2, w - 4, ROW_HEIGHT - 4, 10, 10);
                    g2.setColor(selected ? new Color(88, 190, 108, 170) : new Color(255, 255, 255, 18));
                    g2.drawRoundRect(2, y + 2, w - 5, ROW_HEIGHT - 5, 10, 10);

                    int tx = 14;
                    int ty = y + (ROW_HEIGHT - THUMB) / 2;
                    BufferedImage icon = hit.iconUrl.isEmpty() ? null : MOD_ICON_CACHE.get(hit.iconUrl);
                    if (icon != null) {
                        Shape iconClip = g2.getClip();
                        g2.clip(new RoundRectangle2D.Float(tx, ty, THUMB, THUMB, 12, 12));
                        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
                        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                        double scale = Math.max(THUMB / (double) icon.getWidth(), THUMB / (double) icon.getHeight());
                        int dw = (int) Math.ceil(icon.getWidth() * scale);
                        int dh = (int) Math.ceil(icon.getHeight() * scale);
                        g2.drawImage(icon, tx + (THUMB - dw) / 2, ty + (THUMB - dh) / 2, dw, dh, null);
                        if (oldInterp != null) {
                            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
                        }
                        g2.setClip(iconClip);
                        g2.setColor(new Color(255, 255, 255, 34));
                        g2.setStroke(new BasicStroke(1f));
                        g2.drawRoundRect(tx, ty, THUMB - 1, THUMB - 1, 12, 12);
                    } else {
                        g2.setColor(MOD_TILE_COLORS[Math.floorMod(hit.projectId.hashCode(), MOD_TILE_COLORS.length)]);
                        g2.fillRoundRect(tx, ty, THUMB, THUMB, 12, 12);
                        g2.setFont(uiFont(Font.BOLD, 18));
                        FontMetrics fmLetter = g2.getFontMetrics();
                        String letter = hit.title.isEmpty() ? "?" : hit.title.substring(0, 1).toUpperCase(Locale.ROOT);
                        g2.setColor(new Color(240, 244, 250));
                        g2.drawString(letter, tx + (THUMB - fmLetter.stringWidth(letter)) / 2, ty + (THUMB - fmLetter.getHeight()) / 2 + fmLetter.getAscent());
                    }

                    int textX = 70;
                    g2.setFont(uiFont(Font.PLAIN, 10));
                    FontMetrics fmMeta = g2.getFontMetrics();
                    String meta = (hit.author.isEmpty() ? "" : hit.author + " • ") + formatDownloads(hit.downloads) + " indirme";
                    int metaX = w - 14 - fmMeta.stringWidth(meta);
                    g2.setColor(selected ? new Color(174, 220, 184) : new Color(150, 160, 176));
                    g2.drawString(meta, metaX, y + 25);

                    int titleLimit = metaX - 12;
                    if (installedProjects.contains(hit.projectId)) {
                        g2.setFont(uiFont(Font.BOLD, 9));
                        FontMetrics fmBadge = g2.getFontMetrics();
                        String badge = "KURULU";
                        int bw = fmBadge.stringWidth(badge) + 14;
                        int bh = 16;
                        int bx = metaX - 8 - bw;
                        int by = y + 17;
                        g2.setColor(new Color(38, 96, 56, 240));
                        g2.fillRoundRect(bx, by, bw, bh, 8, 8);
                        g2.setColor(new Color(120, 214, 140, 220));
                        g2.setStroke(new BasicStroke(1f));
                        g2.drawRoundRect(bx, by, bw - 1, bh - 1, 8, 8);
                        g2.setColor(new Color(226, 250, 232));
                        g2.drawString(badge, bx + 7, by + (bh - fmBadge.getHeight()) / 2 + fmBadge.getAscent());
                        titleLimit = bx - 10;
                    }

                    g2.setFont(uiFont(Font.BOLD, 13));
                    g2.setColor(Color.WHITE);
                    Shape oldClip = g2.getClip();
                    g2.clipRect(textX, y, Math.max(0, titleLimit - textX), ROW_HEIGHT);
                    g2.drawString(hit.title, textX, y + 26);
                    g2.setClip(oldClip);

                    g2.setFont(uiFont(Font.PLAIN, 11));
                    g2.setColor(selected ? new Color(208, 224, 214) : new Color(166, 175, 190));
                    g2.clipRect(textX, y, w - textX - 14, ROW_HEIGHT);
                    g2.drawString(hit.description, textX, y + 47);
                    g2.setClip(oldClip);
                }
                g2.dispose();
            }
        }
    }

    private static class ModEntry {
        final Path file;
        final String fileName;
        final String displayName;
        final String version;
        final boolean enabled;

        ModEntry(Path file, String fileName, String displayName, String version, boolean enabled) {
            this.file = file;
            this.fileName = fileName;
            this.displayName = displayName;
            this.version = version;
            this.enabled = enabled;
        }
    }

    private static class ModListPanel extends JPanel {
        private static final int ROW_HEIGHT = 42;
        private List<ModEntry> entries = new ArrayList<>();

        ModListPanel() {
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    toggleMod(e.getY() / ROW_HEIGHT);
                }
            });
        }

        void updateEntries(List<ModEntry> entries) {
            this.entries = new ArrayList<>(entries);
            setPreferredSize(new Dimension(760, Math.max(294, this.entries.size() * ROW_HEIGHT)));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            if (entries.isEmpty()) {
                g2.setFont(uiFont(Font.PLAIN, 12));
                g2.setColor(new Color(160, 169, 184));
                g2.drawString("Henüz mod yok. 'Mod Ara / İndir...' ile mod indir veya .jar dosyalarını mods klasörüne at.", 12, 34);
                g2.dispose();
                return;
            }
            for (int i = 0; i < entries.size(); i++) {
                ModEntry entry = entries.get(i);
                int y = i * ROW_HEIGHT;
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fillRoundRect(2, y + 3, w - 4, ROW_HEIGHT - 6, 8, 8);

                int box = 16;
                int bx = 14;
                int by = y + (ROW_HEIGHT - box) / 2;
                g2.setColor(entry.enabled ? ACCENT : new Color(20, 23, 30));
                g2.fillRoundRect(bx, by, box, box, 4, 4);
                g2.setColor(entry.enabled ? new Color(30, 90, 45) : new Color(120, 128, 142));
                g2.drawRoundRect(bx, by, box, box, 4, 4);
                if (entry.enabled) {
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(bx + 4, by + 8, bx + 7, by + 11);
                    g2.drawLine(bx + 7, by + 11, bx + 12, by + 5);
                }

                String label = entry.displayName;
                if (entry.version != null && !entry.version.isEmpty() && !entry.version.contains("${")) {
                    label += " " + entry.version;
                }
                g2.setFont(uiFont(Font.BOLD, 13));
                FontMetrics fmName = g2.getFontMetrics();
                int textX = 40;
                int textY = y + (ROW_HEIGHT - fmName.getHeight()) / 2 + fmName.getAscent();

                g2.setFont(uiFont(Font.PLAIN, 11));
                FontMetrics fmFile = g2.getFontMetrics();
                int fileX = w - 14 - fmFile.stringWidth(entry.fileName);
                g2.setColor(entry.enabled ? new Color(160, 170, 186) : new Color(116, 122, 136));
                g2.drawString(entry.fileName, fileX, textY);

                g2.setFont(uiFont(Font.BOLD, 13));
                Shape oldClip = g2.getClip();
                g2.clipRect(textX, y, Math.max(0, fileX - textX - 12), ROW_HEIGHT);
                g2.setColor(entry.enabled ? Color.WHITE : new Color(150, 158, 172));
                g2.drawString(label, textX, textY);
                g2.setClip(oldClip);
            }
            g2.dispose();
        }
    }

    private static class ProfileListPanel extends JPanel {
        private static final int ROW_HEIGHT = 64;
        private List<Profile> items = new ArrayList<>();
        private Map<String, Integer> modCounts = new LinkedHashMap<>();

        ProfileListPanel() {
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int row = e.getY() / ROW_HEIGHT;
                    if (row >= 0 && row < items.size()) {
                        Profile picked = items.get(row);
                        if (!picked.id.equals(activeProfileId)) {
                            switchProfile(picked.id);
                            refresh();
                        }
                    }
                }
            });
        }

        void refresh() {
            items = new ArrayList<>();
            modCounts = new LinkedHashMap<>();
            for (String id : profileOrder) {
                Profile p = profiles.get(id);
                if (p == null) {
                    continue;
                }
                items.add(p);
                modCounts.put(p.id, countEnabledMods(root.resolve(p.dir).resolve("mods")));
            }
            setPreferredSize(new Dimension(760, Math.max(254, items.size() * ROW_HEIGHT)));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            for (int i = 0; i < items.size(); i++) {
                Profile p = items.get(i);
                int y = i * ROW_HEIGHT;
                boolean active = p.id.equals(activeProfileId);
                g2.setColor(active ? new Color(52, 108, 68, 200) : new Color(255, 255, 255, 16));
                g2.fillRoundRect(4, y + 3, w - 8, ROW_HEIGHT - 6, 12, 12);
                g2.setColor(active ? new Color(120, 214, 140, 120) : new Color(255, 255, 255, 26));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(4, y + 3, w - 9, ROW_HEIGHT - 7, 12, 12);

                int cx = 22;
                int cy = y + 16;
                int d = 32;
                g2.setColor(active ? new Color(58, 140, 82) : new Color(64, 86, 116));
                g2.fillOval(cx, cy, d, d);
                String letter = p.name.isEmpty() ? "?" : p.name.substring(0, 1).toUpperCase(Locale.ROOT);
                g2.setFont(uiFont(Font.BOLD, 14));
                FontMetrics fl = g2.getFontMetrics();
                g2.setColor(Color.WHITE);
                g2.drawString(letter, cx + (d - fl.stringWidth(letter)) / 2, cy + (d - fl.getHeight()) / 2 + fl.getAscent());

                g2.setFont(uiFont(Font.BOLD, 14));
                g2.setColor(Color.WHITE);
                g2.drawString(p.name, 68, y + 26);

                g2.setFont(uiFont(Font.PLAIN, 11));
                g2.setColor(new Color(158, 168, 184));
                String detail = p.dir + "  •  " + (p.fabric ? "Fabric" : "Vanilla") + "  •  " + modCounts.getOrDefault(p.id, 0) + " mod";
                g2.drawString(detail, 68, y + 47);

                g2.setFont(uiFont(Font.BOLD, 11));
                if (active) {
                    String badge = "AKTİF";
                    FontMetrics fb = g2.getFontMetrics();
                    int bw = fb.stringWidth(badge) + 20;
                    int bx = w - 26 - bw;
                    int by = y + 20;
                    g2.setColor(new Color(58, 140, 82));
                    g2.fillRoundRect(bx, by, bw, 22, 11, 11);
                    g2.setColor(Color.WHITE);
                    g2.drawString(badge, bx + 10, by + 15);
                } else {
                    String tip = "Seçmek için tıkla";
                    FontMetrics fb = g2.getFontMetrics();
                    g2.setColor(new Color(140, 150, 166));
                    g2.drawString(tip, w - 28 - fb.stringWidth(tip), y + 36);
                }
            }
            g2.dispose();
        }
    }

    private static class NavTab extends JButton {
        private boolean active;
        private boolean hovered;

        NavTab(String text) {
            super(text);
            setFont(uiFont(Font.BOLD, 14));
            setForeground(TEXT_DIM);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder());
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> playClickSound());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setActive(boolean value) {
            this.active = value;
            setForeground(value ? Color.WHITE : TEXT_DIM);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (hovered && !active) {
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRoundRect(2, 2, w - 4, h - 8, 6, 6);
            }
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String text = getText();
            int tx = (w - fm.stringWidth(text)) / 2;
            int ty = (h - 6 - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(active ? Color.WHITE : (hovered ? new Color(214, 222, 234) : TEXT_DIM));
            g2.drawString(text, tx, ty);
            if (active) {
                g2.setColor(ACCENT);
                int uw = Math.min(w - 12, fm.stringWidth(text) + 10);
                g2.fillRoundRect((w - uw) / 2, h - 4, uw, 3, 3, 3);
            }
            g2.dispose();
        }
    }

    private static class FlatButton extends JButton {
        private final Color normal;
        private final Color hover;
        private final Color pressed;
        private final int radius;
        private boolean hovered;

        FlatButton(String text, Color normal, Color hover, Color pressed, Color foreground, int radius) {
            super(text);
            this.normal = normal;
            this.hover = hover;
            this.pressed = pressed;
            this.radius = radius;
            setForeground(foreground);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> playClickSound());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean pressedState = getModel().isPressed();
            if (buttonNormal != null) {
                BufferedImage tex = !isEnabled() ? buttonDisabled : ((hovered || pressedState) && buttonHighlighted != null ? buttonHighlighted : buttonNormal);
                int dy = pressedState ? 1 : 0;
                drawNineSlice(g2, tex, 0, dy, w, h, 3, 2);
                g2.setFont(getFont());
                drawCenteredText(g2, getText(), w, h, dy, isEnabled() ? Color.WHITE : new Color(160, 160, 160), true);
            } else {
                Color fill;
                if (!isEnabled()) {
                    fill = new Color(52, 57, 66, 220);
                } else if (pressedState) {
                    fill = pressed;
                } else if (hovered) {
                    fill = hover;
                } else {
                    fill = normal;
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w, h, radius, radius);
                g2.setColor(new Color(255, 255, 255, 36));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
                g2.setFont(getFont());
                drawCenteredText(g2, getText(), w, h, 0, isEnabled() ? getForeground() : new Color(150, 154, 162), false);
            }
            g2.dispose();
        }
    }

    private static class ToggleButton extends JToggleButton {
        private boolean hovered;

        ToggleButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> playClickSound());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (buttonNormal != null) {
                BufferedImage tex = !isEnabled() ? buttonDisabled : (hovered && buttonHighlighted != null ? buttonHighlighted : buttonNormal);
                drawNineSlice(g2, tex, 0, 0, w, h, 3, 2);
                BufferedImage box = null;
                if (isSelected()) {
                    box = hovered ? checkboxSelectedHighlighted : checkboxSelected;
                } else {
                    box = hovered ? checkboxHighlighted : checkboxNormal;
                }
                if (box != null) {
                    int size = Math.min(22, Math.max(16, h - 14));
                    int bx = 10;
                    int by = (h - size) / 2;
                    Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                    g2.drawImage(box, bx, by, size, size, null);
                    if (oldInterp != null) {
                        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
                    }
                }
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                String text = getText();
                int tx = 40;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(new Color(0, 0, 0, 150));
                g2.drawString(text, tx + 1, ty + 1);
                g2.setColor(isEnabled() ? Color.WHITE : new Color(160, 160, 160));
                g2.drawString(text, tx, ty);
                g2.dispose();
                return;
            }
            g2.setColor(isSelected() ? new Color(36, 58, 44, 235) : (hovered ? new Color(47, 53, 66, 240) : new Color(34, 38, 48, 225)));
            g2.fillRoundRect(0, 0, w, h, 8, 8);
            g2.setColor(isSelected() ? new Color(88, 190, 108, 150) : new Color(255, 255, 255, 28));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);

            int box = 15;
            int bx = 9;
            int by = (h - box) / 2;
            g2.setColor(isSelected() ? ACCENT : new Color(20, 23, 30));
            g2.fillRoundRect(bx, by, box, box, 4, 4);
            g2.setColor(isSelected() ? new Color(30, 90, 45) : new Color(120, 128, 142));
            g2.drawRoundRect(bx, by, box, box, 4, 4);
            if (isSelected()) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(bx + 3, by + 8, bx + 6, by + 11);
                g2.drawLine(bx + 6, by + 11, bx + 12, by + 4);
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(getForeground());
            g2.drawString(getText(), 32, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    private static class DarkTextField extends JTextField {
        DarkTextField(String text) {
            super(text);
            setOpaque(false);
            setForeground(Color.WHITE);
            setCaretColor(Color.WHITE);
            setSelectionColor(new Color(64, 140, 84));
            setSelectedTextColor(Color.WHITE);
            setDisabledTextColor(new Color(120, 126, 136));
            setHorizontalAlignment(JTextField.CENTER);
            setFont(uiFont(Font.PLAIN, 13));
            setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEnabled() ? new Color(30, 34, 42, 235) : new Color(22, 24, 29, 190));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            g2.setColor(isEnabled() ? new Color(74, 81, 96, 220) : new Color(48, 52, 60, 180));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ── Giris ekrani (GT6 taklidi, launcher'a gomulu) ─────────────

    private static volatile LoginOverlay loginOverlay;
    private static volatile boolean loginWatcherActive = false;

    private static void startLoginWatcher(Process gameProcess) {
        String base = apiBaseUrl();
        String user = currentUsername;
        if (base.isEmpty() || user == null || user.isBlank() || loginWatcherActive) {
            return;
        }
        loginWatcherActive = true;
        Thread t = new Thread(() -> {
            boolean overlayShown = false;
            try {
                while (gameProcess.isAlive()) {
                    String state = fetchLoginState(base, user);
                    if ("pending".equals(state)) {
                        if (!overlayShown) {
                            SwingUtilities.invokeAndWait(() -> showLoginOverlay(base, user));
                            overlayShown = true;
                        }
                    } else if (overlayShown) {
                        SwingUtilities.invokeAndWait(JudycraftLauncher::hideLoginOverlay);
                        overlayShown = false;
                    }
                    Thread.sleep(1200);
                }
            } catch (InterruptedException ignored) {
            } catch (Exception ignored) {
            } finally {
                try {
                    SwingUtilities.invokeAndWait(JudycraftLauncher::hideLoginOverlay);
                } catch (Exception ignored) {
                }
                loginWatcherActive = false;
            }
        }, "Judycraft-LoginWatcher");
        t.setDaemon(true);
        t.start();
    }

    private static String fetchLoginState(String base, String username) {
        try {
            String url = base + "/api/mc/session?username=" + URLEncoder.encode(username, StandardCharsets.UTF_8);
            HttpURLConnection c = openConnection(url, 1500, 1500);
            c.setRequestProperty("Accept", "application/json");
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) {
                return "";
            }
            String body;
            try (InputStream in = c.getInputStream()) {
                body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            String state = extractJsonString(body, "state");
            return state == null ? "" : state;
        } catch (Exception e) {
            return "";
        }
    }

    private static void showLoginOverlay(String base, String user) {
        if (loginOverlay != null && !loginOverlay.closed) {
            return;
        }
        hideLoginOverlay();
        LoginOverlay overlay = new LoginOverlay(base, user);
        loginOverlay = overlay;
        overlay.open();
    }

    private static void hideLoginOverlay() {
        LoginOverlay overlay = loginOverlay;
        loginOverlay = null;
        if (overlay != null) {
            overlay.close();
        }
    }

    private static final class LoginOverlay {
        private static final int PHOTO_MS = 5000;
        private static final int TOTAL_MS = 35000;
        private static final int FADE_MS = 600;
        private static final int MUSIC_DELAY_MS = 2000;
        private static final int MIN_PASSWORD_LENGTH = 6;
        private static final Color STATUS_NEUTRAL = new Color(178, 186, 200);
        private static final Color STATUS_OK = new Color(120, 232, 120);

        private final String base;
        private final String user;
        private final JFrame window;
        private final OverlayPanel panel;
        private final Timer timer;
        private final List<BufferedImage> photos = new ArrayList<>();
        private final long startNanos = System.nanoTime();
        private final JPasswordField passwordField = new JPasswordField();
        private final JButton loginButton = new JButton("Giriş Yap");
        private final JLabel statusLabel = new JLabel("", JLabel.CENTER);
        private volatile boolean closed = false;
        private boolean musicStarted = false;
        private boolean loginBusy = false;
        private Clip music;

        LoginOverlay(String base, String user) {
            String b = base == null ? "" : base.trim();
            while (b.endsWith("/")) {
                b = b.substring(0, b.length() - 1);
            }
            this.base = b;
            this.user = user == null ? "" : user.trim();

            for (int i = 1; i <= 6; i++) {
                BufferedImage img = loadResourceImage("/login/" + i + ".jpg");
                if (img != null) {
                    photos.add(img);
                }
            }

            panel = new OverlayPanel();
            panel.setBackground(new Color(6, 7, 10));
            panel.setLayout(null);

            passwordField.setFont(overlayFont(Font.PLAIN, 16));
            passwordField.setForeground(Color.WHITE);
            passwordField.setCaretColor(Color.WHITE);
            passwordField.setBackground(new Color(24, 27, 35));
            passwordField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(74, 81, 96), 1, true),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            passwordField.addActionListener(e -> submitLogin());

            loginButton.setFont(overlayFont(Font.BOLD, 15));
            loginButton.setForeground(new Color(10, 14, 10));
            loginButton.setBackground(new Color(86, 227, 86));
            loginButton.setFocusPainted(false);
            loginButton.setBorderPainted(false);
            loginButton.setOpaque(true);
            loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            loginButton.addActionListener(e -> submitLogin());

            statusLabel.setFont(overlayFont(Font.PLAIN, 14));
            statusLabel.setForeground(STATUS_NEUTRAL);
            statusLabel.setOpaque(false);
            statusLabel.setText(this.user.isEmpty()
                    ? "Site şifreni yaz ve Giriş Yap'a bas."
                    : "Oyuncu: " + this.user + " — site şifreni yaz ve Giriş Yap'a bas.");

            panel.add(passwordField);
            panel.add(loginButton);
            panel.add(statusLabel);
            panel.addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    layoutComponents();
                }
            });

            window = new JFrame("Judycraft");
            window.setUndecorated(true);
            window.setAlwaysOnTop(true);
            window.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            window.setContentPane(panel);
            java.awt.Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration().getBounds();
            window.setBounds(screen);

            panel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getX() >= panel.getWidth() - 64 && e.getY() <= 56) {
                        close();
                    }
                }
            });
            panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(javax.swing.KeyStroke.getKeyStroke("ESCAPE"), "close-overlay");
            panel.getActionMap().put("close-overlay", new javax.swing.AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    close();
                }
            });

            timer = new Timer(50, e -> {
                if (closed) {
                    return;
                }
                if (!musicStarted && elapsedMs() >= MUSIC_DELAY_MS) {
                    musicStarted = true;
                    startMusic();
                }
                panel.repaint();
            });
        }

        private static Font overlayFont(int style, int size) {
            String[] preferred = {"Segoe UI", "Arial"};
            List<String> available = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
            for (String name : preferred) {
                if (available.contains(name)) {
                    return new Font(name, style, size);
                }
            }
            return new Font(Font.SANS_SERIF, style, size);
        }

        private int barHeight() {
            return Math.max(160, (int) Math.round(panel.getHeight() * 0.16));
        }

        private void layoutComponents() {
            int w = panel.getWidth();
            int h = panel.getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            int areaH = Math.max(1, h - barHeight());
            int fieldW = Math.min(340, Math.max(200, w / 5));
            int buttonW = 150;
            int gap = 12;
            int x = (w - (fieldW + gap + buttonW)) / 2;
            int y = areaH + 72;
            passwordField.setBounds(x, y, fieldW, 40);
            loginButton.setBounds(x + fieldW + gap, y, buttonW, 40);
            statusLabel.setBounds(20, areaH + 122, w - 40, 24);
        }

        long elapsedMs() {
            return (System.nanoTime() - startNanos) / 1_000_000L;
        }

        void open() {
            window.setVisible(true);
            window.toFront();
            layoutComponents();
            passwordField.requestFocusInWindow();
            timer.start();
        }

        void close() {
            if (closed) {
                return;
            }
            closed = true;
            timer.stop();
            synchronized (this) {
                if (music != null) {
                    try {
                        music.stop();
                    } catch (Exception ignored) {
                    }
                    try {
                        music.close();
                    } catch (Exception ignored) {
                    }
                    music = null;
                }
            }
            window.dispose();
        }

        private void setStatus(String text, Color color) {
            statusLabel.setText(text);
            statusLabel.setForeground(color);
        }

        private void submitLogin() {
            if (closed || loginBusy) {
                return;
            }
            if (base.isEmpty() || user.isEmpty()) {
                setStatus("Sunucu adresi bulunamadı. Launcher'ı yeniden başlat.", ERROR);
                return;
            }
            final String password = new String(passwordField.getPassword());
            if (password.length() < MIN_PASSWORD_LENGTH) {
                setStatus("Şifre en az " + MIN_PASSWORD_LENGTH + " karakter olmalı.", ERROR);
                passwordField.requestFocusInWindow();
                return;
            }
            loginBusy = true;
            loginButton.setEnabled(false);
            loginButton.setText("Kontrol ediliyor...");
            setStatus("Giriş kontrol ediliyor...", STATUS_NEUTRAL);
            new Thread(() -> {
                final String body = postLogin(base, user, password);
                SwingUtilities.invokeLater(() -> handleLoginResult(body));
            }, "Judycraft-LoginRequest").start();
        }

        private String postLogin(String baseUrl, String username, String password) {
            try {
                HttpURLConnection c = openConnection(baseUrl + "/api/mc/login", 4000, 8000);
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                c.setRequestProperty("Accept", "application/json");
                String payload = "{\"username\":\"" + jsonEscape(username) + "\",\"password\":\"" + jsonEscape(password) + "\"}";
                try (OutputStream out = c.getOutputStream()) {
                    out.write(payload.getBytes(StandardCharsets.UTF_8));
                }
                int code = c.getResponseCode();
                InputStream in = code >= 200 && code < 300 ? c.getInputStream() : c.getErrorStream();
                if (in == null) {
                    return "";
                }
                try (InputStream stream = in) {
                    return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                }
            } catch (Exception e) {
                return "";
            }
        }

        private void handleLoginResult(String body) {
            if (closed) {
                return;
            }
            String result = body == null ? "" : extractJsonString(body, "result");
            int remaining = body == null ? 0 : parseIntField(body, "remaining");
            loginButton.setEnabled(true);
            loginButton.setText("Giriş Yap");
            loginBusy = false;
            switch (result) {
                case "OK" -> {
                    loginButton.setEnabled(false);
                    loginButton.setText("Giriş yapıldı");
                    passwordField.setText("");
                    setStatus("Giriş başarılı! Oyuna bağlanılıyor...", STATUS_OK);
                }
                case "WRONG_PASSWORD" -> {
                    setStatus(remaining > 0 ? "Şifre yanlış. Kalan deneme: " + remaining : "Şifre yanlış.", ERROR);
                    passwordField.setText("");
                    passwordField.requestFocusInWindow();
                }
                case "TOO_MANY_ATTEMPTS" -> {
                    setStatus("Çok fazla hatalı deneme. Birazdan oyundan atılacaksın.", ERROR);
                    loginButton.setEnabled(false);
                    loginButton.setText("Giriş yapıldı");
                }
                case "TOO_SHORT" -> {
                    setStatus("Şifre en az " + MIN_PASSWORD_LENGTH + " karakter olmalı.", ERROR);
                    passwordField.requestFocusInWindow();
                }
                case "NOT_REGISTERED" -> setStatus("Bu Minecraft adı siteye bağlanmamış. Siteden bağla.", ERROR);
                case "EMAIL_NOT_CONFIRMED" -> setStatus("E-posta adresin doğrulanmamış.", ERROR);
                case "RATE_LIMITED" -> setStatus("Çok fazla deneme yapıldı. Biraz bekleyip tekrar dene.", ERROR);
                case "NOT_PENDING" -> setStatus("Giriş oturumu bulunamadı. Oyuna tekrar bağlan.", ERROR);
                default -> setStatus("Sunucuya ulaşılamadı. Birazdan tekrar dene.", ERROR);
            }
        }

        private static String jsonEscape(String value) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < value.length(); i++) {
                char ch = value.charAt(i);
                switch (ch) {
                    case '\\' -> sb.append("\\\\");
                    case '"' -> sb.append("\\\"");
                    case '\n' -> sb.append("\\n");
                    case '\r' -> sb.append("\\r");
                    case '\t' -> sb.append("\\t");
                    default -> {
                        if (ch < 0x20) {
                            sb.append(String.format("\\u%04x", (int) ch));
                        } else {
                            sb.append(ch);
                        }
                    }
                }
            }
            return sb.toString();
        }

        private void startMusic() {
            Thread t = new Thread(() -> {
                try {
                    java.net.URL url = JudycraftLauncher.class.getResource("/login/music.wav");
                    if (url == null) {
                        return;
                    }
                    Clip clip;
                    try (AudioInputStream in = AudioSystem.getAudioInputStream(url)) {
                        clip = AudioSystem.getClip();
                        clip.open(in);
                    }
                    synchronized (this) {
                        if (closed) {
                            clip.close();
                            return;
                        }
                        music = clip;
                    }
                    clip.start();
                } catch (Exception ignored) {
                }
            }, "Judycraft-LoginMusic");
            t.setDaemon(true);
            t.start();
        }

        private final class OverlayPanel extends JPanel {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                int barH = barHeight();
                int areaH = Math.max(1, h - barH);
                g2.setColor(new Color(6, 7, 10));
                g2.fillRect(0, 0, w, h);

                long elapsed = elapsedMs();
                int idx = photos.isEmpty() ? -1 : Math.min(photos.size() - 1, (int) (elapsed / PHOTO_MS));
                if (idx >= 0) {
                    BufferedImage img = photos.get(idx);
                    // Foto kirpilmadan tamamen gorunsun; alt yazilar ile cubuk arasinda bosluk kalsin.
                    int gap = Math.max(14, Math.min(38, areaH / 40));
                    int photoH = Math.max(1, areaH - gap);
                    double scale = Math.min((double) w / img.getWidth(), (double) photoH / img.getHeight());
                    int dw = (int) Math.round(img.getWidth() * scale);
                    int dh = (int) Math.round(img.getHeight() * scale);
                    int dx = (w - dw) / 2;
                    int dy = (photoH - dh) / 2;
                    long since = elapsed - (long) idx * PHOTO_MS;
                    float alpha = Math.max(0f, Math.min(1f, since / (float) FADE_MS));
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                    g2.drawImage(img, dx, dy, dw, dh, null);
                    g2.setComposite(AlphaComposite.SrcOver);
                }

                // Alt kontrol cubugu: foto ve yazilar bu alana girmez.
                g2.setColor(new Color(10, 11, 15));
                g2.fillRect(0, areaH, w, barH);
                g2.setColor(new Color(46, 50, 62));
                g2.drawLine(0, areaH, w, areaH);

                int pct = (int) Math.min(100, elapsed * 100 / TOTAL_MS);
                String title = "NOW LOADING " + pct + "%";
                g2.setFont(displayFont(Font.BOLD, 28));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(title)) / 2;
                int ty = areaH + 34;
                g2.setColor(new Color(0, 0, 0, 180));
                g2.drawString(title, tx + 2, ty + 2);
                g2.setColor(Color.WHITE);
                g2.drawString(title, tx, ty);

                int bw = Math.min(620, w - 160);
                int bh = 10;
                int bx = (w - bw) / 2;
                int by = areaH + 48;
                g2.setColor(new Color(25, 28, 34, 230));
                g2.fillRoundRect(bx, by, bw, bh, bh, bh);
                g2.setColor(new Color(86, 227, 86));
                int fillW = Math.max(bh, (int) ((bw - 4) * (pct / 100.0)));
                g2.fillRoundRect(bx + 2, by + 2, Math.min(fillW, bw - 4), bh - 4, bh - 4, bh - 4);

                String closeText = "Kapat (ESC)";
                g2.setFont(overlayFont(Font.PLAIN, 13));
                fm = g2.getFontMetrics();
                g2.setColor(new Color(235, 238, 245, 220));
                g2.drawString(closeText, w - fm.stringWidth(closeText) - 18, 30);
                g2.dispose();
            }
        }
    }
}
