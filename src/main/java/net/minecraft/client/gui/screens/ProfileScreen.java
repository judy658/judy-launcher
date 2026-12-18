package net.minecraft.client.gui.screens;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jspecify.annotations.Nullable;

public class ProfileScreen extends Screen {
   private static final Component INFO_TEXT = Component.literal("Değişiklikler için oyunu yeniden başlat.");
   private static final Component INVALID_TEXT = Component.literal("3-16 karakter: harf, sayı veya _");
   private final Screen lastScreen;
   @Nullable
   private EditBox nameEdit;
   @Nullable
   private EditBox pathEdit;
   @Nullable
   private Button saveButton;
   private boolean slim;
   @Nullable
   private Component statusText;
   @Nullable
   private Supplier<PlayerSkin> previewSkin;

   public ProfileScreen(final Screen lastScreen) {
      super(Component.literal("Profil"));
      this.lastScreen = lastScreen;
   }

   @Override
   protected void init() {
      this.slim = this.readModel().equalsIgnoreCase("SLIM");
      this.nameEdit = new EditBox(this.font, this.width / 2 - 100, 58, 200, 20, Component.literal("Kullanıcı adı"));
      this.nameEdit.setMaxLength(16);
      this.nameEdit.setValue(this.minecraft.getUser().getName());
      this.nameEdit.setResponder(value -> this.updateSaveState());
      this.addRenderableWidget(this.nameEdit);
      this.pathEdit = new EditBox(this.font, this.width / 2 - 100, 86, 200, 20, Component.literal("Skin PNG yolu"));
      this.pathEdit.setMaxLength(512);
      this.pathEdit.setHint(Component.literal("C:\\...\\skin.png veya run/skins/local.png"));
      this.addRenderableWidget(this.pathEdit);
      this.addRenderableWidget(
         Button.builder(Component.literal("İçeri Aktar"), button -> this.importSkin())
            .bounds(this.width / 2 - 102, 112, 100, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal("Skini Kaldır"), button -> this.removeSkin())
            .bounds(this.width / 2 + 2, 112, 100, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(this.modelLabel(), button -> {
            this.slim = !this.slim;
            button.setMessage(this.modelLabel());
            this.writeModel();
            this.refreshPreview();
         }).bounds(this.width / 2 - 100, 138, 200, 20).build()
      );
      this.refreshPreview();
      PlayerSkinWidget preview = new PlayerSkinWidget(70, 100, this.minecraft.getEntityModels(), this::getPreviewSkin);
      preview.setX(this.width - 92);
      preview.setY(44);
      this.addRenderableWidget(preview);
      this.saveButton = Button.builder(Component.literal("Kaydet"), button -> this.save())
         .bounds(this.width / 2 - 102, 184, 100, 20)
         .build();
      this.addRenderableWidget(this.saveButton);
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_BACK, button -> this.onClose())
            .bounds(this.width / 2 + 2, 184, 100, 20)
            .build()
      );
      this.updateSaveState();
      this.refreshStatus();
   }

   private void refreshPreview() {
      GameProfile profile = new GameProfile(this.minecraft.getUser().getProfileId(), this.minecraft.getUser().getName());
      this.previewSkin = this.minecraft.getSkinManager().createLookup(profile, false);
   }

   private PlayerSkin getPreviewSkin() {
      if (this.previewSkin != null) {
         return this.previewSkin.get();
      }
      return DefaultPlayerSkin.get(this.minecraft.getUser().getProfileId());
   }

   private void writeModel() {
      try {
         Files.writeString(this.modelFile(), this.slim ? "SLIM" : "WIDE");
      } catch (IOException ignored) {
      }
   }

   private Component modelLabel() {
      return Component.literal("Model: " + (this.slim ? "İnce (3px)" : "Geniş (4px)"));
   }

   private Path skinFile() {
      return this.minecraft.gameDirectory.toPath().resolve("skins").resolve("local.png");
   }

   private Path modelFile() {
      return this.minecraft.gameDirectory.toPath().resolve("skin_model.txt");
   }

   private String readModel() {
      try {
         if (Files.isRegularFile(this.modelFile())) {
            return Files.readString(this.modelFile()).trim();
         }
      } catch (IOException ignored) {
      }
      return "WIDE";
   }

   private void refreshStatus() {
      Path skin = this.skinFile();
      if (Files.isRegularFile(skin)) {
         try {
            BufferedImage image = ImageIO.read(skin.toFile());
            String size = image != null ? image.getWidth() + "x" + image.getHeight() : "?";
            this.statusText = Component.literal("Skin: local.png (" + size + ")");
         } catch (Exception e) {
            this.statusText = Component.literal("Skin: local.png");
         }
      } else {
         this.statusText = Component.literal("Skin: yok (varsayılan görünüm)");
      }
   }

   private void importSkin() {
      if (this.pathEdit == null) {
         return;
      }
      String raw = this.pathEdit.getValue().trim();
      if (raw.length() > 1 && raw.startsWith("\"") && raw.endsWith("\"")) {
         raw = raw.substring(1, raw.length() - 1).trim();
      }
      if (raw.isEmpty()) {
         this.statusText = Component.literal("Önce skin PNG dosyasının yolunu yaz");
         return;
      }
      try {
         Path source = Paths.get(raw);
         if (!source.isAbsolute()) {
            source = this.minecraft.gameDirectory.toPath().resolve(source);
         }
         if (!Files.isRegularFile(source)) {
            this.statusText = Component.literal("Dosya bulunamadı: " + source);
            return;
         }
         BufferedImage image = ImageIO.read(source.toFile());
         if (image == null || image.getWidth() != 64 || (image.getHeight() != 64 && image.getHeight() != 32)) {
            this.statusText = Component.literal("Geçersiz skin: 64x64 veya 64x32 PNG olmalı");
            return;
         }
         Path target = this.skinFile();
         Files.createDirectories(target.getParent());
         if (!source.toAbsolutePath().normalize().equals(target.toAbsolutePath().normalize())) {
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
         }
         this.pathEdit.setValue("");
         this.refreshStatus();
         if (this.statusText != null) {
            this.statusText = Component.literal(this.statusText.getString() + " - yüklendi");
         }
         this.refreshPreview();
      } catch (Throwable e) {
         this.statusText = Component.literal("Skin yüklenemedi: " + e);
      }
   }

   private void removeSkin() {
      try {
         Files.deleteIfExists(this.skinFile());
      } catch (IOException ignored) {
      }
      this.refreshStatus();
      this.refreshPreview();
   }

   private boolean isValidName(final String name) {
      return name != null && name.matches("[A-Za-z0-9_]{3,16}");
   }

   private void updateSaveState() {
      if (this.saveButton != null) {
         this.saveButton.active = this.nameEdit != null && this.isValidName(this.nameEdit.getValue().trim());
      }
   }

   private void save() {
      if (this.nameEdit == null) {
         return;
      }
      String name = this.nameEdit.getValue().trim();
      if (!this.isValidName(name)) {
         return;
      }
      try {
         Files.writeString(new File(this.minecraft.gameDirectory, "username.txt").toPath(), name);
      } catch (IOException ignored) {
      }
      this.writeModel();
      this.onClose();
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
      super.extractRenderState(graphics, mouseX, mouseY, a);
      graphics.centeredText(this.font, this.title, this.width / 2, 20, -1);
      graphics.centeredText(this.font, INFO_TEXT, this.width / 2, 34, -1);
      graphics.centeredText(this.font, Component.literal("Kullanıcı adı"), this.width / 2, 46, -1);
      graphics.centeredText(this.font, Component.literal("Skin PNG yolu"), this.width / 2, 74, -1);
      if (this.statusText != null) {
         graphics.centeredText(this.font, this.statusText, this.width / 2, 164, -1);
      }
      graphics.centeredText(this.font, Component.literal("Mevcut skin"), this.width - 57, 150, -1);
      if (this.nameEdit != null && !this.isValidName(this.nameEdit.getValue().trim())) {
         graphics.centeredText(this.font, INVALID_TEXT, this.width / 2, 210, -2142128);
      }
   }
}
