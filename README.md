# Meteor Accounts list searchbar

An add-on for [Meteor Client](https://meteorclient.com) that adds a search bar to the top of the Accounts screen. Type to filter your account list by username (case-insensitive, "contains" match).

100% vibecoded!!!

## Install

1. Install Fabric and Meteor Client for your Minecraft version.
2. Download the latest jar from the [Releases](../../releases) page.
3. Put the jar in your `.minecraft/mods` folder next to Meteor Client.
4. Launch the game and open Meteor's Accounts screen.

## Build it yourself

```
./gradlew build
```

On Windows, use `gradlew.bat build`. The jar ends up in `build/libs/`.

## Notes

Meteor's internals change between versions, so this may break on a new Meteor update. If it does, open an issue.

## License

CC0-1.0, see [LICENSE](LICENSE).
