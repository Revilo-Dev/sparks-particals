const {spawn}=require('node:child_process');
const fs=require('node:fs');
const mc=process.argv[2];if(!['1.21.1','26.3'].includes(mc))throw Error('Target required');
const args=['/d','/c','gradlew.bat',':neoforge-'+mc+':runServer','--offline','--console=plain','-Djavax.net.ssl.trustStoreType=Windows-ROOT','-Djavax.net.ssl.trustStore=NONE'];
if(process.env.SPARKS_JDK_PATHS)args.push('-Porg.gradle.java.installations.paths='+process.env.SPARKS_JDK_PATHS);
const p=spawn('cmd.exe',args,{cwd:require('node:path').resolve(__dirname,'..'),windowsHide:true});let loaded=false,ready=false;let text='';
p.stdout.on('data',b=>{text+=b;loaded ||= text.includes('Sparks');if(!ready&&/Done \([0-9.]+s\)/.test(text)){ready=true;p.stdin.write('sparks particle spawn\nsparks particle spawn sparks:ember_ring ~ ~1 ~\nsparks particle clear\nstop\n');}if(text.length>100000)text=text.slice(-50000);});p.stderr.on('data',b=>text+=b);
p.on('exit',code=>{fs.mkdirSync('build',{recursive:true});fs.writeFileSync('build/smoke-'+mc+'.log',text);console.log(JSON.stringify({target:mc,code,loaded,ready,spawn:text.includes("Spawned sparks:aura"),clear:text.includes("Cleared Sparks particles")}));process.exitCode=ready&&code===0&&text.includes("Spawned sparks:aura")&&text.includes("Cleared Sparks particles")?0:1;});
