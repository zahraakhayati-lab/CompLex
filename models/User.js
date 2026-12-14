const mongoose = require('mongoose');

const userSchema = new mongoose.Schema({
    name: {
        type: String,
        required: [true, 'وارد کردن نام الزامی است'],
        trim: true
    },
    speakingStarted: { type: Boolean, default: false },
    email: {
        type: String,
        required: [true, 'وارد کردن ایمیل الزامی است'],
        unique: true,
        lowercase: true,
        trim: true
    },
    password: {
        type: String,
        required: [true, 'وارد کردن رمز عبور الزامی است'],
        minlength: 6
    },
    englishLevel: {
        type: String,
        enum: ['Beginner', 'Intermediate', 'Advanced'],
        default: 'Beginner'
    },
    userType: {
        type: String,
        enum: [
            'High School Student',
            'University Student',
            'Graduate Student',
            'Software Developer',
            'Researcher',
            'Working Professional',
            'Other'
        ],
        default: 'University Student'
    },
    interests: [{
        type: String,
        enum: [
            'Programming', 'Algorithms', 'AI & Machine Learning', 'Data Structures',
            'Computer Networks', 'Operating Systems', 'Databases', 'Cybersecurity',
            'Cloud Computing', 'Web Development', 'Software Engineering', 'Computer Architecture'
        ]
    }],
    savedWords: [{ type: mongoose.Schema.Types.ObjectId, ref: 'Word' }],
    level: { type: Number, default: 1, min: 1 },
    xp: { type: Number, default: 0, min: 0 },
    lives: { type: Number, default: 5, min: 0, max: 5 },
    streak: { type: Number, default: 0, min: 0 },
    lastLoginDate: { type: Date, default: null },
    loginDays: [{ type: Number, min: 0, max: 6 }],
    completedSteps: [{ type: String }],
    avatar: { type: String, default: '' },
    bestCompetitionScore: { type: Number, default: 0, min: 0 },
    resetPasswordCode: { type: String, default: null },
    resetPasswordExpires: { type: Date, default: null },
    lastHeartRefillDate: { type: Date, default: null } // ✅ فیلد جدید
}, { timestamps: true });

module.exports = mongoose.model('User', userSchema);