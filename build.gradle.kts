plugins {
  id("me.roundaround.allay")
}

allay {
  displayName.set("Display Shelves")
  description.set("Sneak to put a single item on a shelf, and seal shelves with honeycomb.")
  authors.set(listOf("Roundaround"))
  license.set("MIT")
  homepage.set("https://modrinth.com/mod/display-shelves")
  repository.set("https://github.com/Roundaround/mc-display-shelves")
  issues.set("https://github.com/Roundaround/mc-display-shelves/issues")
  logoFile.set("assets/displayshelves/banner.png")
  requiredSide.set("server")

  gametest {
    // Acknowledge the Minecraft EULA for the throwaway worlds the headless
    // server game test spins up.
    eula.set(true)
  }

  modrinth {
    projectId.set("display-shelves")
  }

  curseforge {
    projectId.set(1867778)
  }

  release {
    versionType.set("release")
    minecraftVersions("26.1".."26.1.2")
    changelogDir.set(file("changelogs"))
  }
}
