const { execSync, spawn } = require('child_process');
const fs = require('fs');

const mysqlBin = 'C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysql.exe';
const db = 'medicinal_plant_db';
const user = 'root';
const pass = '74521*zzr';
const sqlFile = 'C:\\Users\\23816\\medicinal-plant-system\\docs\\full_data.sql';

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

    // Remove -- comment lines (but keep text in strings)
    // Simple approach: remove lines that start with -- (after trimming)
    const cleanLines = [];
    for (const line of content.split('\n')) {
        const trimmed = line.trim();
        if (trimmed.startsWith('--')) continue; // Remove full-line comments
        // For inline -- comments, we'd need a proper tokenizer - skip for now
        cleanLines.push(line);
    }

    // Also remove USE statements
    const cleanContent = cleanLines
        .filter(l => !l.trim().startsWith('USE ') && !l.trim().startsWith('SET '))
        .join('\n');

    // Split by semicolon to get statements
    let ok = 0, fail = 0;
    let current = '';
    let inString = false;

    for (let i = 0; i < cleanContent.length; i++) {
        const ch = cleanContent[i];

        // Track string state (simple - doesn't handle escaped quotes perfectly but close enough)
        if (ch === "'" && (i === 0 || cleanContent[i-1] !== '\\')) {
            inString = !inString;
        }

        if (ch === ';' && !inString) {
            const stmt = current.trim();
            current = '';

            if (stmt.startsWith('INSERT ') || stmt.startsWith('insert ')) {
                // Remove inline -- comments from the statement
                const stmtClean = stmt.replace(/--[^\n]*/g, '').replace(/\s+/g, ' ').trim();

                if (stmtClean.length > 0) {
                    const result = await execMysqlStream(stmtClean);

                    if (result.code === 0) {
                        const tableMatch = stmtClean.match(/INSERT\s+INTO\s+(\w+)/i);
                        ok++;
                        if (tableMatch) console.log(`OK: ${tableMatch[1]}`);
                    } else {
                        fail++;
                        const tableMatch = stmtClean.match(/INSERT\s+INTO\s+(\w+)/i);
                        const errLine = (result.err + result.out).split('\n').find(l => l.includes('ERROR')) || '';
                        console.log(`FAIL: ${tableMatch ? tableMatch[1] : '?'} - ${errLine.substring(0, 200)}`);
                    }
                }
            }
        } else {
            current += ch;
        }
    }

    console.log(`\nTotal: ${ok} statements ok, ${fail} failed`);
}

main().catch(console.error);
