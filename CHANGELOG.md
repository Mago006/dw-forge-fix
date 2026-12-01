# Changelog

All notable changes to Dynamic Waters Forge Fix. Format: [Keep a Changelog](https://keepachangelog.com/), versions: [SemVer](https://semver.org/).

## [1.0.0] - unreleased
### Fixed
- Dynamic Waters (14.0.0–14.1.0) on Forge 1.20.1 could not reach Minecraft's surface rules
  (`Surface rules out of reach (NoSuchMethodException: ...SurfaceRules$Context.updateXZ(int,int))`),
  so every river cut was dressed in grass. The fix redirects Dynamic Waters' reflection lookups to the
  production (SRG) method names, so river cuts get each biome's own surface again.
