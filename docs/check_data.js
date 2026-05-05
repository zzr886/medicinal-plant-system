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
        proc.on('close', code => resolve(out));
    });
}

async function main() {
    const result = await execMysql(`
        SELECT 'sys_user' as tbl, COUNT(*) as cnt FROM sys_user WHERE deleted=0
        UNION ALL SELECT 'plant_category', COUNT(*) FROM plant_category WHERE deleted=0
        UNION ALL SELECT 'medicinal_plant', COUNT(*) FROM medicinal_plant WHERE deleted=0
        UNION ALL SELECT 'culture_story', COUNT(*) FROM culture_story WHERE deleted=0
        UNION ALL SELECT 'qa_question', COUNT(*) FROM qa_question WHERE deleted=0
        UNION ALL SELECT 'qa_answer', COUNT(*) FROM qa_answer WHERE deleted=0
        UNION ALL SELECT 'plant_upload', COUNT(*) FROM plant_upload WHERE deleted=0;
    `);
    console.log(result);
}

main().catch(console.error);
