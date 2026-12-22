const fs = require('fs');
const path = require('path');

const parts = [
    'data/part1.json',
    'data/part2.json',
    'data/part3.json',
    'data/part4.json',
    'data/part5.json',
    'data/part6.json',
    'data/part7.json',
    'data/part8.json',
    'data/part9.json'
];

const allWords = [];

for (const part of parts) {
    const filePath = path.join(__dirname, part);
    if (!fs.existsSync(filePath)) {
        console.error(`❌ Missing file: ${part}`);
        process.exit(1);
    }
    const data = JSON.parse(fs.readFileSync(filePath, 'utf-8'));
    allWords.push(...data);
    console.log(`✅ Loaded ${data.length} words from ${part}`);
}

const seen = new Set();
const unique = allWords.filter(word => {
    const key = word.englishWord.toLowerCase();
    if (seen.has(key)) return false;
    seen.add(key);
    return true;
});

fs.writeFileSync(
    path.join(__dirname, 'dictionaryData.json'),
    JSON.stringify(unique, null, 2),
    'utf-8'
);

console.log(`\n🎉 Total: ${unique.length} unique dictionary words written to dictionaryData.json`);