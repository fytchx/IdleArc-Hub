import {readFile} from 'node:fs/promises';
import {fileURLToPath} from 'node:url';
import {resolve} from 'node:path';

const root=fileURLToPath(new URL('..',import.meta.url));
const read=async path=>JSON.parse(await readFile(resolve(root,path),'utf8'));
const [datasets,registry]=await Promise.all([
 read('data/manifests/datasets.json'),read('intake/source-registry.json')
]);
const args=process.argv.slice(2);
const rawOnly=args.includes('--raw'),curatedOnly=args.includes('--curated'),asJson=args.includes('--json');
if(rawOnly&&curatedOnly){console.error('Use --raw or --curated, not both.');process.exit(2);}
const query=args.filter(a=>!['--raw','--curated','--json'].includes(a)).join(' ').toLowerCase().trim();
const terms=query.split(/\s+/).filter(Boolean);
const entries=[
 ...(!rawOnly?datasets.datasets.map(x=>({section:'curated',...x,searchText:[x.id,x.title,x.category,x.status,x.game_version,x.source?.reference,x.notes].join(' ')})):[]),
 ...(!curatedOnly?registry.sources.map(x=>({section:'intake',...x,searchText:[x.id,x.title,x.kind,x.status,x.game_version,x.original_filename,...(x.tags||[]),x.notes].join(' ')})):[])
];
const matches=entries.filter(e=>terms.every(term=>e.searchText.toLowerCase().includes(term)));
if(asJson){console.log(JSON.stringify(matches.map(({searchText,...fields})=>fields),null,2));}
else{
 console.log('Results: '+matches.length+' / '+entries.length+(query?' for '+JSON.stringify(query):''));
 for(const item of matches){
  console.log('\n['+item.section+'] '+item.title+' ('+item.id+')');
  console.log('  '+(item.game_version||'version unknown')+' | '+item.status);
  console.log('  '+(item.path||item.storage?.url||'location not provided'));
 }
 if(!matches.length)console.log('Try another name, version, tag or record ID.');
}
