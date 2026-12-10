## 📦 Dependencias y Requisitos

Este plugin ha sido diseñado para funcionar en servidores **Paper** o **Purpur** para la 1.21.11; Para que todas las funcionalidades operen correctamente, es **obligatorio** tener instalados los siguientes plugins en el servidor. 

El plugin se cargará **antes** que estas dependencias y compartirá el classpath con ellas, por lo que es vital que las versiones sean compatibles con tu versión de Minecraft.

### 🔌 Dependencias Requeridas

| **Vault** || **DiscordSRV** | | **UltimateLogger** |
| **InteractiveChat** | | **InteractiveChatDiscordSrvAddon** | 
| **CommandAPI** | | **PlaceholderAPI** | | **WorldGuard** 
| **AuraSkills** || **PacketEvents** | | **PvPManager** | 

---

### ⚙️ Configuración de Dependencias (Paper `plugin.yml` / `paper-plugin.yml`)

Para los desarrolladores o administradores avanzados, el plugin define sus dependencias en el archivo de configuración de Paper de la siguiente manera:

```yaml
dependencies:
  server:
    Vault:
      load: BEFORE
      required: true
      join-classpath: true
    DiscordSRV:
      load: BEFORE
      required: true
      join-classpath: true
    UltimateLogger:
      load: BEFORE
      required: true
      join-classpath: true
    InteractiveChat:
      load: BEFORE
      required: true
      join-classpath: true
    InteractiveChatDiscordSrvAddon:
      load: BEFORE
      required: true
      join-classpath: true
    CommandAPI:
      load: BEFORE
      required: true
      join-classpath: true
    PlaceholderAPI:
      load: BEFORE
      required: true
      join-classpath: true
    WorldGuard:
      load: BEFORE
      required: true
      join-classpath: true
    AuraSkills:
      load: BEFORE
      required: true
      join-classpath: true
