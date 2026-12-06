[English](README.md) | [简体中文](README.zh-CN.md)

# Earth: Lore (`earth_lore`)

Shared **knowledge-gating and research framework** for the Earth series (corresponding to design volume `10-lore-framework.md`).

Provides research desks, literature items (blank notes, research notes, tomes), player/team knowledge persistence, recipe/machine/capability gating APIs, knowledge tree UI, JEI gating overlays, and legacy migration hooks. Built-in metadata defines 14 disciplines (`GEO` / `CHE` / `MAT` / `ENG` / `AGR` / `BIO` / `MED` / `PHY` / `CMP` / `AST` / `FUT` / `XUA` / `MAG` / `THE`); concrete knowledge nodes are contributed via datapack registries by each discipline mod.

## Environment & Optional Integrations

- **Minecraft**: `26.1.2` | **NeoForge**: `26.1.2.124` | **Java**: `25` | **Mod ID**: `earth_lore` | **Version**: `0.1.0`
- **FTB Teams** (`[26.1.2.1,)`, optional): Shared team knowledge when `knowledge_scope = team`.
- **JEI** (`[29.53.0.112,)`, client optional): Displays knowledge lock badges, quality caps, and gated-item info pages.

## Project Layout

- `common/`: Pure Java core algorithms & validators (DAG topology, reachability, soft/hard gates, quality caps, atomic research allocation, migration ledger) with JUnit 5 tests.
- `neoforge-26.1.2/`: NeoForge 26.1.2 mod module (datapack registries, blocks/items, networking, Mixin gates, GUI screens, JEI plugin, and 23 GameTests).

## Build

```powershell
cd neoforge-26.1.2
.\gradlew.bat build --console=plain
```

Artifact: `neoforge-26.1.2/build/libs/earth-lore-neoforge-26.1.2-0.1.0.jar`. See [ACCEPTANCE.md](ACCEPTANCE.md).

## Governance & Compliance

- [NOTICE.md](./NOTICE.md) — Original authorship, public API/format references & non-affiliation notice
- [CONTRIBUTING.md](./CONTRIBUTING.md) — Contribution & bilingual documentation guidelines
- [SECURITY.md](./SECURITY.md) — Security policy & issue reporting
- [CHANGELOG.md](./CHANGELOG.md) — Version history
- [LICENSE](./LICENSE) — GNU AGPLv3
