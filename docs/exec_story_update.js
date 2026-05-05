const { spawn } = require('child_process');
const fs = require('fs');

const mysqlBin = 'C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysql.exe';
const db = 'medicinal_plant_db';
const user = 'root';
const pass = '74521*zzr';

function execMysql(sql) {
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
    const sql = fs.readFileSync('C:\\Users\\23816\\medicinal-plant-system\\docs\\update_story_images.sql', 'utf8');
    const result = await execMysql(sql);
    if (result.code === 0) {
        console.log('Story cover images updated successfully!');
    } else {
        console.log('Error:', result.err);
    }
}

main().catch(console.error);
