# 1.0.1

- Restore player-target filtering for the Notes target Phials only and Bones target altar only settings.
- Limit the Phials filter to the non-instanced, ground-level Rimmington portal area within 20 tiles of Phials, with noted bones selected.
- Limit the altar target filter to a PoH instance near a supported chapel altar, with building mode off and unnoted bones selected.
- Update setting descriptions and documentation to describe these limits.

# 0.1.4-alpha

- Preserve all native and RuneLite player menu options during both bone-target filters, including item Use and spell/widget targets.
- Keep player entries in their original order while continuing to filter unrelated non-player targets.
- Add regression coverage for all player action types, crowded houses and the active outdoor Phials filter.
- Use the latest released RuneLite API by default and declare the standard Plugin Hub build explicitly.

# 0.1.3-alpha

- Added the optional altar target filter for selected unnoted bones.
- Kept Cancel and interface controls available during filtering.

# 0.1.2-alpha

- Set the indicator X offset default to 36 while preserving custom offsets.
- Added a gold highlight for the closest unnoted bone on the lowest occupied inventory row.

# 0.1.1-alpha

- Added green camera alignment and orange partial-overlap states before bone selection.
- Restored ordinary floor movement and both front-tile destinations around the altar.
- Improved highlight layering and indicator placement beside the inventory.
- Added selected-item fallback and the optional noted-bone target filter near Phials.
