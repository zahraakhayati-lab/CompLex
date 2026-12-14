require('dotenv').config();
const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');
const authRoutes = require('./routes/authRoutes');
const wordRoutes = require('./routes/wordRoutes');
const learningRoutes = require('./routes/learningRoutes');
const competitionRoutes = require('./routes/competitionRoutes');

const app = express();

app.use(cors());
app.use(express.json());

app.use((req, res, next) => {
    console.log('➡️', req.method, req.url);
    res.on('finish', () => console.log('✅', res.statusCode, req.url));
    next();
});

app.use('/api/auth', authRoutes);
app.use('/api/words', wordRoutes);
app.use('/api/learning', learningRoutes);
app.use('/api/competition', competitionRoutes);

mongoose.connect(process.env.MONGO_URI)
    .then(() => console.log('Connected to MongoDB'))
    .catch((err) => console.error('Database connection error', err.message));

app.get('/', (req, res) => {
    res.status(200).json({ message: "Server and database are ready" });
});

const PORT = 3000;
app.listen(PORT, '0.0.0.0', (err) => {
    if (err) {
        console.error("Server startup error:", err);
    } else {
        console.log(`Server is running on port ${PORT}`);
    }
});