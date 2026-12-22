const mongoose = require('mongoose');
const fs = require('fs');
const path = require('path');
require('dotenv').config();

const DictionaryWord = require('./models/DictionaryWord');

const dictionaryData = JSON.parse(
    fs.readFileSync(path.join(__dirname, 'dictionaryData.json'), 'utf-8')
);

const seedDictionary = async () => {
    try {
        if (mongoose.connection.readyState === 0) {
            await mongoose.connect(process.env.MONGO_URI);
            console.log('✅ Connected to MongoDB');
        }

        await DictionaryWord.deleteMany({});
        console.log('🗑️ Old dictionary words cleared');

        const inserted = await DictionaryWord.insertMany(dictionaryData);
        console.log(`🌱 ${inserted.length} dictionary words inserted`);

        return inserted;
    } catch (error) {
        console.error('❌ Error seeding dictionary:', error.message);
        throw error;
    }
};

if (require.main === module) {
    (async () => {
        try {
            await seedDictionary();
            await mongoose.disconnect();
            console.log('🔌 Disconnected from MongoDB');
            process.exit(0);
        } catch (error) {
            process.exit(1);
        }
    })();
}

module.exports = seedDictionary;