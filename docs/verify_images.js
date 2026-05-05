const { spawn } = require('child_process');

const mysqlBin = 'C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysql.exe';
const db = 'medicinal_plant_db';
const user = 'root';
const pass = '74521*zzr';

function execMysql(sql) {
    return new Promise((resolve) => {
        const proc = spawn(mysqlBin, ['-u', user, `-p${pass}`, db, '-e', sql], {
            windowsHide: true,
            stdio: ['pipe', 'pipe', 'pipe']
        });
        let out = '';
        proc.stdout.on('data', d => out += d);
        proc.on('close', () => resolve(out));
    });
}

async function main() {
    console.log('=== plant_upload ===');
    const r1 = await execMysql("SELECT id, name, image FROM plant_upload WHERE deleted=0;");
    console.log(r1);
    console.log('=== medicinal_plant sample (first 5) ===');
    const r2 = await execMysql("SELECT id, name, image FROM medicinal_plant WHERE deleted=0 LIMIT 5;");
    console.log(r2);
    console.log('=== culture_story sample (first 3) ===');
    const r3 = await execMysql("SELECT id, title, cover_image FROM culture_story WHERE deleted=0 LIMIT 3;");
    console.log(r3);
}

main().catch(console.error);
