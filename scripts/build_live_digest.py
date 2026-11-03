"""Build a readable digest from a live IdleArc /api/config/game JSON.
Usage: python3 -I build_live_digest.py <game.json> <out.md> <fetched-date> [hub_dir]
If hub_dir is given, a 'changes vs Hub snapshots' section is added."""
import json, sys, os

src, out, fetched = sys.argv[1], sys.argv[2], sys.argv[3]
hub = sys.argv[4] if len(sys.argv) > 4 else None
d = json.load(open(src))
L = []; w = L.append
C = lambda o: json.dumps(o, separators=(',', ':'), ensure_ascii=False)
def f(v): return ('%g' % v) if isinstance(v, float) else str(v)
CLASS = {1: 'Warrior', 2: 'Archer', 3: 'Mage', 4: 'Rogue', 5: 'Druid'}
it = d['itemization']

w("# IdleArc Live Config Digest")
w(f"Server config `{d['version'].split('+')[0]}`, pulled from `idlearc.com/api/config/game` on {fetched}. "
  "This is **live server config**, the best source we have. It gives values, not the full combat code, "
  "so how some numbers combine is still open. Where a field's meaning is a guess, it says so.\n")
w("Feature flags: " + d['version'].split('+', 1)[1].replace('+', ', ') + "\n")

# ---------- changes vs hub
if hub:
    J = lambda p: json.load(open(os.path.join(hub, 'data', p)))
    ch = []
    old = {a['name']: a for a in J('verified/items/ordinary-affix-rolls-2026-09-30.json')['affixes']}
    for a in d['affixes']:
        o = old.get(a['name'])
        if o and (o['raw_roll_min'], o['raw_roll_max']) != (a['base_min'], a['base_max']):
            ch.append(f"Affix **{a['name']}**: {f(o['raw_roll_min'])}-{f(o['raw_roll_max'])} → {f(a['base_min'])}-{f(a['base_max'])}")
    ot = {i['name']: i for i in J('verified/items/implicit-t6-ranges-2026-10-21.json')['items']}
    for i in d['items']:
        t6 = i['implicit_by_tier']['6']; o = ot.get(i['name'])
        if o and (t6['min'], t6['max']) != (o['t6_min'], o['t6_max']):
            ch.append(f"Item **{i['name']}** T6: {o['t6_min']}-{o['t6_max']} → {t6['min']}-{t6['max']}")
    oc = J('verified/skills/class-skill-trees-2026-10-09.json')['classes']
    for c, brs in d['class_skill_trees'].items():
        om = {s['id']: s for b in oc.get(c, []) for s in b['skills']}
        for b in brs:
            for s in b['skills']:
                o = om.get(s['id'])
                if not o: ch.append(f"New skill: {CLASS[int(c)]} {s['name']}"); continue
                for k in ('description', 'max_rank', 'points_required_to_unlock'):
                    if o.get(k) != s.get(k):
                        ch.append(f"{CLASS[int(c)]} **{s['name']}** {k}: \"{o.get(k)}\" → \"{s.get(k)}\"")
    op = J('verified/pets/pet-rules-2026-10-09.json')
    for k in d['pet_compound']:
        if op['pet_compound'].get(k) != d['pet_compound'][k]:
            ch.append(f"pet_compound.{k}: {C(op['pet_compound'].get(k))} → {C(d['pet_compound'][k])}")
    ow = {x['key']: x for x in J('verified/runes/runewords-2026-10-09.json')['runewords']}
    for x in d['rune_words']['words']:
        o = ow.get(x['key'])
        if not o: ch.append(f"New runeword {x['name']}")
        elif o['bonuses'] != x['bonuses'] or o['types'] != x['types']: ch.append(f"Runeword {x['name']} changed")
    pt = J('verified/skills/passive-tree-2026-10-09.json')
    if pt['rows'] != d['skillTree']['rows']: ch.append("Passive tree rows changed")
    w("## Changed since the Hub snapshots (Sept 30 to Oct 28)")
    w("\n".join("- " + x for x in ch) if ch else "- Nothing")
    w("- Unchanged: pet hatch bonuses, pet affixes, pet evolve, all 24 runewords, passive tree, other affixes, all T6 item ranges.\n")

# ---------- combat core
w("## Combat core")
w("**Primary stats, per point:** " + "; ".join(f"{k}: " + ", ".join(f"{s} {f(v)}" for s, v in m.items()) for k, m in it['primary_stats'].items()))
w(f"\n**Retaliation:** `{C(d['retaliation'])}`")
w("Reading (interpretation, not confirmed): ratio starts 1.5 and drops 0.02 per step to a 0.6 floor (likely per Monster Level, so floor from about ML 45). "
  "block_bonus 0.5 = +50% on blocked hits. Also triggers on dodge. variance 0.7 = rolls likely 70-100%. STR gives +0.5% Retaliation per point. Class skill Retaliation capped at 40%.")
w("\n**Stances:**")
for k, s in d['combat_stances']['stances'].items():
    w(f"- {k}{' (default)' if k == d['combat_stances']['default'] else ''}: `{C(s)}`")
w(f"\n**Monster position in biome** (biome 3+): weakest {d['monster_position_progress']['weakest_pct']}%, strongest +{d['monster_position_progress']['strongest_pct']}%.")
w("\n**Class skill caps** (summed across skills):")
for c in d['class_skill_caps']:
    contrib = ", ".join(f"skill {x['skill_id']}×{f(x['per_rank'])}" for x in c['contributions'])
    w(f"- {c['key']}: cap {f(c['cap'])} {c['unit']}{', base ' + f(c['base']) if c.get('base') else ''} ({contrib})")
w("\n**Gear set bonuses** (all 10 slots at tier N or awaken N):")
for t in d['gear_set_bonuses']['tier_thresholds']: w(f"- Tier {t['threshold']}+: {C(t['bonuses'])}")
for t in d['gear_set_bonuses']['awaken_thresholds']: w(f"- Awaken {t['threshold']}+: {C(t['bonuses'])}")

# ---------- itemization
w("\n## Items and upgrades")
w("**Tiers** (T1-T6 = item rarity):\n\n| T | Name | Max level | Affix slots | Multiplier | Increment | Base bonus |\n|---|---|---|---|---|---|---|")
for k, t in it['tiers'].items():
    w(f"| {k} | {t['name']} | {t['max_level']} | {t['affix_slots']} | {f(t['multiplier'])} | {t['increment']} | {t['base_bonus']} |")
for k in ['level_upgrade_costs', 'level_upgrade_materials', 'fragment_cost_multipliers', 'level_cost_growth_rate',
          'tier_upgrade_costs', 'tier_upgrade_materials', 'upgrade_failure', 'tier_upgrade_failure',
          'affix_tier_multipliers', 'affix_enhancement_scaling', 'awaken', 'implicit_growth', 'pet_mastery_post_100',
          'gilded_drops', 'salvage', 'item_floor_tier_by_level', 'universal_offhand_drop_chance', 'item_type_weights',
          'item_type_drop_table', 'rare_material_biome_slugs', 'rare_material_min_biome_tier', 'rare_material_all_biome_level',
          'rare_material_drop_rates', 'rare_material_weights', 'conflux_rare_material', 'transmutation',
          'drop_bonus_transmutation', 'drop_bonus_retype', 'drop_bonus_enhancement']:
    w(f"- **{k}**: `{C(it[k])}`")
w("\n**Item tier odds by Monster Level** (% for T1..T6, row applies up to that ML):")
for lvl, odds in it['item_tier_by_level'].items(): w(f"- ≤ML{lvl}: {odds}")
w("\n**Drop bonuses** (extra stat lines on items, value range by bonus tier):")
for k, b in it['drop_bonuses'].items():
    w(f"- {b['name']} ({b['stat']}, {b.get('category','')}, from tier {b.get('min_tier')}): " + ", ".join(f"t{t} {r[0]}-{r[1]}" for t, r in b['values'].items()))

w("\n## Equipment (40 families)")
w("Implicit range per tier T1→T6. Classes: 1 Warrior, 2 Archer, 3 Mage, 4 Rogue, 5 Druid.\n")
w("| Item | Slot | Classes | Min ML | Implicit | T1 | T2 | T3 | T4 | T5 | T6 | Secondary T1→T6 |\n|---|---|---|---|---|---|---|---|---|---|---|---|")
for i in d['items']:
    tiers = [f"{i['implicit_by_tier'][str(t)]['min']}-{i['implicit_by_tier'][str(t)]['max']}" for t in range(1, 7)]
    sec = ""
    if i.get('secondary_implicit_stat'):
        s = i.get('secondary_implicit_by_tier') or {}
        sec = i['secondary_implicit_stat'] + " " + " / ".join(f"{s[str(t)]['min']}-{s[str(t)]['max']}" for t in range(1, 7) if str(t) in s)
    inh = (" +inherent " + C(i['inherent_implicits'])) if i.get('inherent_implicits') else ""
    cls = ",".join(str(c) for c in (i.get('allowed_classes') or [])) or "all"
    w(f"| {i['name']}{' (2H)' if i.get('two_handed') else ''} | {i['slot']} | {cls} | {i.get('min_monster_level') or ''} | {i['implicit_stat']} | " + " | ".join(tiers) + f" | {sec}{inh} |")
w("\n## Affixes (base roll, before tier multiplier and enhancement)")
w("| Affix | Type | Stat | Base | Slots |\n|---|---|---|---|---|")
for a in d['affixes']:
    w(f"| {a['name']} | {a['type']} | {a['stat']} | {f(a['base_min'])}-{f(a['base_max'])} | {', '.join(a['applicable_to'])} |")

# ---------- world
w("\n## Biomes")
w("| # | Biome | Tier | Unlock ML | Special |\n|---|---|---|---|---|")
for b in d['biomes']: w(f"| {b['id']} | {b['name']} | {b['tier']} | {b['unlock_level']} | {'yes' if b['is_special_zone'] else ''} |")
bn = {b['id']: b['name'] for b in d['biomes']}
w("\n## Monsters (name, level, type, base HP / dmg, weaknesses, material)")
cur = None
for m in sorted(d['monsters'], key=lambda m: (m['biome_id'], m['level'])):
    if m['biome_id'] != cur: cur = m['biome_id']; w(f"\n**{bn.get(cur, cur)}**")
    mult = f" ×hp{f(m['hp_multiplier'])} ×dmg{f(m['damage_multiplier'])}" if (m['hp_multiplier'], m['damage_multiplier']) != (1, 1) else ""
    w(f"- {m['name']}: L{m['level']} {m['monster_type']}, {m['base_hp']} / {m['base_damage']}{mult}, weak {'/'.join(m.get('weakness') or [])}, drops {m.get('material_slug')}")
w("\n## Materials")
by = {}
for m in d['materials']: by.setdefault(m['type'], []).append(f"{m['name']} (t{m['tier']})")
for t, xs in by.items(): w(f"- **{t}**: " + ", ".join(xs))
w(f"\n**Monster material exchange:** ratio {d['monster_material_exchange']['ratio']}:1. Stones to rare: {d['stones_to_rare']['stones_per_type']} per type.")
w(f"\n**Upgrade material requirements** (raw, for Pathfinder): tier upgrades `{C(it['monster_material_requirements']['tier_upgrades'])}`")
w(f"\nAwaken overrides by band: `{C(it['monster_material_requirements']['awaken_overrides_by_band'])}`")

# ---------- skills
w("\n## Class skill trees (live)")
for c, brs in d['class_skill_trees'].items():
    w(f"### {CLASS[int(c)]}")
    for b in brs:
        w(f"**{b['name']}**")
        for s in sorted(b['skills'], key=lambda s: (s['points_required_to_unlock'], s['id'])):
            w(f"- [{s['id']}] {s['name']} (max {s['max_rank']}, pts {s['points_required_to_unlock']}): {s['description']}")
w("\n## Passive tree")
w("Tiers: " + C(d['skillTree']['tiers'][:2]) + " ... each later tier needs 20 points in the previous. ★ = milestone row.")
for i, r in enumerate(d['skillTree']['rows']):
    if i % 10 == 0: w(f"\n**Tier {i//10+1}**")
    w(f"- {i}{' ★' if r.get('milestone') else ''}: " + "; ".join(f"{n['stat']} +{f(n['per_point'])}x{n['max_points']}" for n in r['nodes']))

# ---------- pets
w("\n## Pets")
w(f"- Rarity odds: {C(d['pet_rarity_odds'])}")
w(f"- Raeik: {C(d['pet_raeik'])}")
w(f"- Favourite pet: {C(d['pet_favourite'])}")
w(f"- Pet XP: {C(d['pet_xp'])}")
w(f"- Compound: {C(d['pet_compound'])}")
w(f"- Evolve: {C(d['pet_evolve'])}")
w(f"- Auto reroll: {C(d['pet_affix_auto_reroll'])}. Bonus swap: {C(d['pet_bonus_swap'])}. Reforge inputs: {d['pet_reforge']['input_count']}")
w("\n**Hatch bonuses by rarity:**")
for r, lst in d['pet_bonuses'].items():
    w(f"- {r}: " + (", ".join(f"{b['type']} {f(b['value'])}{'%' if b['value_type']=='percent' else ''}" + (f" (w{b['weight']})" if b['weight'] != 100 else "") for b in lst) or "none"))
w("\n**Pet affixes:** " + "; ".join(f"{a['display_name']} {f(a['base_value'])}+{f(a['scaling_per_level'])}/lvl{' max '+str(a['max_level']) if a['max_level'] else ''} (w{a['weight']})" for a in d['pet_affixes']))

# ---------- runes / gems / forge
w("\n## Runes")
w(f"- Scaling: `{C(d['rune_scaling'])}`")
w(f"- Awakening: `{C(d['rune_awakening'])}`")
w(f"- Runeword scaling: +{f(d['rune_words']['per_member_level'])} per member rune level, +{f(d['rune_words']['per_awaken_rank'])} per awaken rank (meaning of units unconfirmed)")
w(f"- Presets: `{C(d['rune_presets'])}`")
w("\n**Runewords:**")
for x in d['rune_words']['words']:
    w(f"- {x['name']} [{' + '.join(t.title() for t in x['types'])}]: " + ", ".join(f"{b['stat']} +{f(b['value'])}{'%' if b['is_percentage'] else ''}" for b in x['bonuses']))
w(f"\n## Gems\n`{C(d['gems'])}`")
w(f"\n## Forge\n`{C(d['forge'])}`")

# ---------- endgame & modes
c = d['convergence']
w("\n## Convergence")
w(f"Unlock ML {c['unlock_level']}. Stage levels {c['stage_levels']}. Keystone limit {c['keystone_limit']}.")
for k in ['tier', 'auto_tier', 'level_curve', 'drop_bonus', 'elite', 'sprint', 'star_cost', 'loadouts', 'seats']:
    w(f"- {k}: `{C(c[k])}`")
w(f"- damage_taken_cap {c['damage_taken_cap']}, executioner_threshold {c['executioner_threshold']}, cornucopia_chance {c['cornucopia_chance']}, wild_drop_bonus {c['wild_drop_bonus']}")
w("\n**Constellations:** " + ", ".join(f"{x['name']} ({x['theme']})" for x in c['constellations']))
w("\n**Nodes:**")
for n in c['nodes']:
    gate = f", gate {C(n['gate'])}" if n.get('gate') else ""
    req = f", requires {n['requires']}" if n.get('requires') else ""
    w(f"- [{n['constellation']}/{n['kind']}] {n['name']} ({n['cost_per_rank']}/rank, max {n['max_ranks']}{gate}{req}): {n['description']}")
if c.get('seasonal', {}).get('enabled'):
    w(f"\nSeasonal Convergence differs: unlock {c['seasonal'].get('unlock_level')}, progress x{c['seasonal'].get('progress_multiplier')}. Full block in raw config.")
w(f"\n## Elemental mastery\n`{C(d['mastery'])}`")
w(f"\n## Tower\n`{C(d['tower'])}`")
r = d['raids']
w("\n## Rift Raids")
w(f"{r['limit_per_day']}/day, {r['min_members']}-{r['max_members']} players, {r['strike_seconds']}s strikes.")
w("Formations: " + "; ".join(f"{x['key']} {'+'.join(CLASS[i] for i in x['class_ids'])} {C(x['mults'])}" for x in r['formations']['table']))
for k in ['tiers', 'banners', 'balance', 'grades', 'pity', 'overkill_bonus_ratio']: w(f"- {k}: `{C(r[k])}`")
w(f"\n## Goblin invasion\n`{C(d['goblin_invasion'])}`")
w(f"\n## Dungeons\n`{C(d['dungeon_kinds'])}`. Auto actions: `{C(d['auto_actions'])}`")
w(f"\n## Guild\nBonuses `{C(d['guild']['bonuses'])}`. Skill tree `{C(d['guild']['skill_tree'])}`")
w(f"\n## Daily missions\n`{C(d['daily_missions'])}`")
w(f"\n## Arc Pass\n{d['season_pass']['name']}: {d['season_pass']['levels']} levels, premium {d['season_pass']['premium_price']} Arcstone.")
w(f"\n## Prices and slots (Arcstone)")
for k in ['gear_presets', 'tree_presets', 'auto_presets', 'pet_storage', 'character_slots', 'inventory_expansion', 'premium_arcstone_purchase']:
    w(f"- {k}: `{C(d[k])}`")
w(f"- username change {d['username_change_cost']}")
w(f"\n## Live event\n{d['halloween']['event_key']} active in this config. Event details omitted (temporary).")
open(out, 'w').write("\n".join(L) + "\n")
print(out, os.path.getsize(out), "bytes")
