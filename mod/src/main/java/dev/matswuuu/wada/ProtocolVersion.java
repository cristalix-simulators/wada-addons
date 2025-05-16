package dev.matswuuu.wada;

import lombok.Generated;
import gg.cristalix.enginex.transfer.ModTransfer;

public class ProtocolVersion {
   private static byte shopClick;
   private static byte dialogSelect;
   private static byte confirmRequest;
   private static byte sphereClick;
   private static byte sphereCollision;
   private static byte treeAnyClick;
   private static byte treeUpgrade;
   private static byte treeReset;
   private static byte zoneCollision;
   private static byte phraseClick;
   private static byte byteScreenButton;
   private static byte cameraYaw;
   private static byte interactiveStructureClick;
   private static byte reconnectSelect;
   private static byte queueLeave;
   private static byte m7tSelect;
   private static byte requestGlobalTopMenu;
   private static byte requestStatsTopMenu;
   private static byte requestDataTopMenu;
   private static byte openTopMenu;
   private static byte filtersTopMenu;

   public static void loadProtocols(ModTransfer data) {
      byte protocolVersion = data.readByte();
      shopClick = data.readByte();
      dialogSelect = data.readByte();
      confirmRequest = data.readByte();
      sphereClick = data.readByte();
      sphereCollision = data.readByte();
      treeAnyClick = data.readByte();
      treeUpgrade = data.readByte();
      treeReset = data.readByte();
      zoneCollision = data.readByte();
      if (protocolVersion >= 2) {
         phraseClick = data.readByte();
      }

      if (protocolVersion >= 3) {
         byteScreenButton = data.readByte();
      }

      if (protocolVersion >= 4) {
         cameraYaw = data.readByte();
      }

      if (protocolVersion >= 5) {
         interactiveStructureClick = data.readByte();
      }

      if (protocolVersion >= 6) {
         reconnectSelect = data.readByte();
      }

      if (protocolVersion >= 7) {
         queueLeave = data.readByte();
      }

      if (protocolVersion >= 8) {
         m7tSelect = data.readByte();
      }

      if (protocolVersion >= 9) {
         requestGlobalTopMenu = data.readByte();
         requestStatsTopMenu = data.readByte();
         requestDataTopMenu = data.readByte();
         filtersTopMenu = data.readByte();
         openTopMenu = data.readByte();
      }
   }

   @Generated
   public static byte getDialogSelect() {
      return dialogSelect;
   }

   @Generated
   public static byte getConfirmRequest() {
      return confirmRequest;
   }

   @Generated
   public static byte getSphereClick() {
      return sphereClick;
   }

   @Generated
   public static byte getSphereCollision() {
      return sphereCollision;
   }

   @Generated
   public static byte getTreeAnyClick() {
      return treeAnyClick;
   }

   @Generated
   public static byte getTreeUpgrade() {
      return treeUpgrade;
   }

   @Generated
   public static byte getTreeReset() {
      return treeReset;
   }

   @Generated
   public static byte getZoneCollision() {
      return zoneCollision;
   }

   @Generated
   public static byte getByteScreenButton() {
      return byteScreenButton;
   }

   @Generated
   public static byte getCameraYaw() {
      return cameraYaw;
   }

   @Generated
   public static byte getInteractiveStructureClick() {
      return interactiveStructureClick;
   }

   @Generated
   public static byte getReconnectSelect() {
      return reconnectSelect;
   }

   @Generated
   public static byte getQueueLeave() {
      return queueLeave;
   }

   @Generated
   public static byte getM7tSelect() {
      return m7tSelect;
   }

   @Generated
   public static byte getRequestStatsTopMenu() {
      return requestStatsTopMenu;
   }

   @Generated
   public static byte getRequestDataTopMenu() {
      return requestDataTopMenu;
   }

   @Generated
   public static byte getOpenTopMenu() {
      return openTopMenu;
   }

   @Generated
   public static byte getFiltersTopMenu() {
      return filtersTopMenu;
   }
}
