const { spawn } = require('child_process');
const fs = require('fs');

const mysqlBin = 'C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysql.exe';
const db = 'medicinal_plant_db';
const user = 'root';
const pass = '74521*zzr';
const sqlFile = 'C:\\Users\\23816\\medicinal-plant-system\\docs\\fix_data.sql';

function execMysqlStream(sql) {
    return new Promise((resolve) => {
        const proc = spawn(mysqlBin, ['-u', user, `-p${pass}`, db], {
            windowsHide: true,
            stdio: ['pipe', 'pipe', 'pipe']
        });
        let out = '', err = '';
        proc.stdout.on('data', d => out += d);
        proc.stderr.on('data', d => err += d);
        proc.on('close', code => resolve({ code, out, err }));
        proc.on('error', e => resolve({ code: -1, out: '', err: e.message }));
        proc.stdin.write(sql);
        proc.stdin.end();
    });
}

async function main() {
    const content = fs.readFileSync(sqlFile, 'utf8');
    const result = await execMysqlStream(content);
    if (result.code === 0) {
        console.log('All fix data imported successfully!');
    } else {
        console.log('Exit code:', result.code);
        console.log('Error:', result.err);
    }
}

main().catch(console.error);
