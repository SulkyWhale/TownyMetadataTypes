# TownyMetadataTypes
[![](https://jitpack.io/v/sulkywhale/townymetadatatypes.svg)](https://jitpack.io/#sulkywhale/townymetadatatypes)
[![Javadoc](https://shields.io/badge/Javadoc-blue)](https://javadoc.jitpack.io/com/github/sulkywhale/townymetadatatypes/latest/javadoc/)

A library for [Towny](https://github.com/TownyAdvanced/Towny) that provides more advanced data types and migrations for Towny object metadata.

## Data Types

This library currently comes with the following custom metadata types:

- `MoneyDataField` - An extension to the `DecimalDataField` within Towny, with values formatted for money.
- `ResidentBooleanMapDataField` - A map with a resident key and a boolean value.
- `ResidentDataField` - A resident.
- `ResidentIntegerMapDataField` - A map with a resident key and an integer value.
- `ResidentDecimalMapDataField` - A map with a resident key and a decimal value.
- `ResidentListDataField` - A list of residents.
- `StringListDataField` - A list of strings.
- `TownBlockListDataField` - A list of town blocks.

If you would like a specific data type to be added, please create an [Ideas' discussion](https://github.com/SulkyWhale/TownyMetadataTypes/discussions/new?category=ideas) for it.

## Getting Started

1. Add the project as a dependency for your project:

   <details>
   <summary>Maven</summary>
   
   Add the following to your pom.xml:
       
    ```xml
    <repositories>
        <repository>
            <id>jitpack.io</id>
            <url>https://jitpack.io</url>
        </repository>
    </repositories>
    ```
    ```xml
    <dependency>
        <groupId>com.github.sulkywhale</groupId>
        <artifactId>townymetadatatypes</artifactId>
        <version>3.0.0</version>
    </dependency>
    ```
   
   Shade and relocate the package to include it in your project and avoid namespace conflicts:
    
   Replace `{your package}` with the top-level package of your project.
    ```xml
   <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-shade-plugin</artifactId>
      <version>3.6.2</version>
      <configuration>
         <dependencyReducedPomLocation>${project.build.directory}/dependency-reduced-pom.xml</dependencyReducedPomLocation>
          <minimizeJar>true</minimizeJar> <!-- This line is optional. It will remove unused classes, which may break other libraries -->
          <relocations>
              <relocation>
                  <pattern>io.github.sulkywhale.townymetadatatypes</pattern>
                  <shadedPattern>{your package}.townymetadatatypes</shadedPattern>
              </relocation>
          </relocations>
      </configuration>
      <executions>
          <execution>
              <phase>package</phase>
              <goals>
                  <goal>shade</goal>
              </goals>
          </execution>
      </executions>
   </plugin>
    ```
   
   </details>
   
   <details>
   <summary>Gradle</summary>
   
   Add the following to your build.gradle.kts:
   
   ```kotlin
   repositories {
       maven { url = uri("https://jitpack.io") }
      // ...
   }
   ```
   ```kotlin
   dependencies {
       implementation("com.github.sulkywhale:townymetadatatypes:3.0.0")
      // ...
   }
   ```
   
   Add the shadowJar plugin to include this project in your own project:
   
   ```kotlin
   plugins {
       // ...
      id("com.gradleup.shadow") version "9.6.1"
   }
   ```
   
   Relocate the package to avoid namespace conflicts:
   
   Replace `{your package}` with the top-level package of your project.
   
   ```kotlin
   tasks.shadowJar {
       relocate("io.github.sulkywhale.townymetadatatypes", "{your package}.townymetadatatypes")
       minimize() // This line is optional. It will remove unused classes, which may break other libraries
   }
   ```
   
   </details>

2. Register the data types you wish to use in the `onEnable()` method for your plugin:
    
    ```java
     @Override
     public void onEnable() {
         CustomDataFieldRegistrar.registerDataField(StringListDataField.class);
         CustomDataFieldRegistrar.registerDataField(ResidentIntegerMapDataField.class);
     }
    ```

You can now use these metadata types as you would use any built-in metadata types in Towny.

### Usage Examples

Save metadata:

```java
public void saveStringList(Town town) {
    StringListDataField sldf = new StringListDataField("myplugin_list", Arrays.asList("Tree", "Grass", "Dirt"));
    town.addMetaData(sldf);
    // Same for the rest of the Towny objects and custom metadata types
}
```

Load metadata:

```java
public void useStringList(Town town) {
   if (town.hasMeta("myplugin_list")) {
       List<String> list = town.getMetadata("myplugin_list", StringListDataField.class).getValue();
       // Use object value
   }
   // Same for the rest of the Towny objects and custom metadata types
}
```

See [this page](https://github.com/SulkyWhale/TownyMetadataTypes/wiki/Using-Migrations) on how to use the different data field migrations.

Please note that these data types will not be available until after the server has loaded, because Towny deserializes all metadata on the first tick of the server. If your plugin relies on metadata, using these data types, to load, listen to the [LoadedMetadataEvent](https://townyadvanced.github.io/Towny/javadoc/release/com/palmergames/bukkit/towny/event/LoadedMetadataEvent.html) event and run your logic in the listener.

If you are not familiar with how Towny metadata works, visit the [Towny wiki](https://github.com/TownyAdvanced/Towny/wiki/Configuring-Metadata-in-Towny-objects.) to learn more.

## License

TownyMetadataTypes is licensed under the GNU LGPL v3. Please see the [license](/LICENSE.md) for more information.
