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
    const result = await execMysql('SELECT id, name, latin_name FROM medicinal_plant WHERE deleted=0 ORDER BY id;');
    console.log(result);
}

main().catch(console.error);
