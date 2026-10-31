import {readFile, writeFile} from 'node:fs/promises';
import {resolve} from 'node:path';
import {fileURLToPath} from 'node:url';

function renderCatalog(datasets,sources){
 const catOrder=["items","upgrades","materials","monsters","pets","runes","combat","skills","mastery","events","economy","other"];
 const groupName={items:"Items and equipment",upgrades:"Upgrades and awakening",materials:"Materials and farming",monsters:"Monsters and biomes",pets:"Pets",runes:"Runes and runewords",combat:"Combat formulas",skills:"Skills and classes",mastery:"Mastery levels and XP",events:"Events",economy:"Economy",other:"Other data"};
 const out=[
 "# IdleArc Hub | Catalog","",
 "**Start with reviewed game data.** Unsorted originals remain safely indexed in [Intake](intake/README.md) instead of crowding the clean data folders.","",
 `**${datasets.length} curated dataset(s) | ${sources.length} raw source reference(s)**`,"",
 "## Quick access","",
 "- [Verified facts](data/verified/README.md) · [Estimates and models](data/estimated/README.md) · [Wiki content](wiki/README.md) · [Artwork](assets/README.md)",
 "- [Arcana integrations](arcana/README.md) · [Historical archives](archives/README.md) · [Raw intake](intake/README.md)",
 "- [How to find anything](docs/SEARCH-AND-INTAKE.md) · [Source registry](intake/source-registry.json) · [Dataset registry](data/manifests/datasets.json)","",
 "## Reviewed data by topic",""
 ];
 const groups=new Map();
 for(const d of datasets){const k=catOrder.includes(d.category)?d.category:"other";if(!groups.has(k))groups.set(k,[]);groups.get(k).push(d);}
 if(!datasets.length){
  out.push("_No reviewed datasets yet. Start with the indexed raw source below, then promote verified records here._","");
 }else{
  for(const category of catOrder){
   const entries=(groups.get(category)||[]).slice().sort((a,b)=>a.id.localeCompare(b.id));
   if(!entries.length)continue;
   out.push("### "+groupName[category],"");
   for(const e of entries){
    const label=String(e.title).replaceAll("|","/");
    out.push(`- **[${label}](${e.path})** · ${e.game_version} · ${e.status} · \`${e.id}\``);
   }
   out.push("");
  }
 }
 out.push("## Raw originals (searchable, not yet reviewed)","","| Source | Version | Status | Original location |","| --- | --- | --- | --- |");
 if(!sources.length)out.push("| _None indexed yet_ | | | |");
 for(const item of sources.slice().sort((a,b)=>a.id.localeCompare(b.id))){
  const clean=s=>String(s).replaceAll("|","/");
  const where=item.storage?.url?`[Open original](${item.storage.url})`:"Not linked";
  out.push(`| **${clean(item.title)}** (\`${clean(item.id)}\`) | ${clean(item.game_version||"unknown")} | ${clean(item.status)} | ${where} |`);
 }
 out.push("","Raw files stay in their original storage until reviewed. This table is an **index**, not a copy or verified extraction.","",
 "## Searching","",
 "Use GitHub's repository search for names, tags and IDs, or clone the repository and run:","",
 "\`\`\`bash",
 'npm run search -- "1.3.13"',
 'npm run search -- "runes" --raw',
 "\`\`\`","",
 "The catalog is generated from the two registries by `npm run catalog`. Run `npm run check` before committing changes.","");
 return out.join("\n");
}

export {renderCatalog};
async function main(){
 const root=fileURLToPath(new URL('..', import.meta.url));
 const read=async path=>JSON.parse(await readFile(resolve(root,path),'utf8'));
 const [datasets,sources]=await Promise.all([read('data/manifests/datasets.json'),read('intake/source-registry.json')]);
 const text=renderCatalog(datasets.datasets,sources.sources);
 const target=resolve(root,'CATALOG.md');
 if(process.argv.includes('--check')){
  const saved=await readFile(target,'utf8').catch(()=>null);
  if(saved!==text){console.error('CATALOG.md is out of date. Run npm run catalog.');process.exitCode=1;}
  else console.log('Catalog matches the registries.');
 }else{await writeFile(target,text,'utf8');console.log('Updated CATALOG.md');}
}
if(process.argv[1]&&resolve(process.argv[1])===fileURLToPath(import.meta.url))await main();
