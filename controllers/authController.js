const User = require('../models/User');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');

// ================= توابع اصلی لاگین و ثبت‌نام =================
exports.login = async (req, res) => {
    try {
        const { email, password } = req.body;
        console.log("Login attempt for:", email);

        const user = await User.findOne({ email });
        if (!user) {
            console.log("User not found");
            return res.status(400).json({ message: "User not found" });
        }

        const isMatch = await bcrypt.compare(password, user.password);
        if (!isMatch) {
            console.log("Invalid credentials");
            return res.status(400).json({ message: "Invalid credentials" });
        }

        const token = jwt.sign(
            { id: user._id },
            process.env.JWT_SECRET || 'secret_key',
            { expiresIn: '30d' }
        );

        console.log("Login successful for:", email);

        return res.status(200).json({
            token: token,
            message: "Login successful",
            user: {
                id: user._id,
                name: user.name,
                email: user.email,
                streak: user.streak || 0,
                loginDays: user.loginDays || [],
                xp: user.xp || 0,
                lives: user.lives || 5,
                level: user.level || 1,
                completedSteps: user.completedSteps || [],
                avatar: user.avatar || '',
                bestCompetitionScore: user.bestCompetitionScore || 0
            }
        });

    } catch (error) {
        console.error("Login Server Error:", error);
        return res.status(500).json({ message: "Server error" });
    }
};

exports.register = async (req, res) => {
    try {
        const { name, email, password } = req.body;
        let user = await User.findOne({ email });
        if (user) return res.status(400).json({ message: "User already exists" });

        const salt = await bcrypt.genSalt(10);
        const hashedPassword = await bcrypt.hash(password, salt);

        user = new User({ name, email, password: hashedPassword });
        await user.save();

        const token = jwt.sign({ id: user._id }, process.env.JWT_SECRET || 'secret_key', { expiresIn: '30d' });
        res.status(201).json({ message: "Registered successfully", token, user });
    } catch (error) {
        res.status(500).json({ message: "Server error" });
    }
};

exports.getMe = async (req, res) => {
    try {
        const user = await User.findById(req.user.id).select('-password');
        if (!user) return res.status(404).json({ message: 'User not found' });

        // Return a stable DTO for Android: Kotlin expects "id", while MongoDB stores "_id".
        res.json({
            user: {
                id: user._id.toString(),
                name: user.name,
                email: user.email,
                streak: user.streak || 0,
                loginDays: user.loginDays || [],
                xp: user.xp || 0,
                lives: user.lives ?? 5,
                level: user.level || 1,
                englishLevel: user.englishLevel || null,
                userType: user.userType || null,
                interests: user.interests || [],
                completedSteps: user.completedSteps || [],
                avatar: user.avatar || '',
                bestCompetitionScore: user.bestCompetitionScore || 0
            }
        });
    } catch (error) {
        res.status(500).json({ message: "Server error" });
    }
};

// ================= توابع آپدیت (این‌ها رو اضافه کردم که ارور نده) =================
exports.updateProfile = async (req, res) => {
    try {
        const { userType, englishLevel, interests } = req.body;
        const user = await User.findByIdAndUpdate(
            req.user.id,
            { userType, englishLevel, interests },
            { new: true }
        ).select('-password');
        res.json({ user });
    } catch (error) {
        res.status(500).json({ message: "Server error" });
    }
};

exports.updateStats = async (req, res) => {
    try {
        const { xp, lives, level, streak, loginDays } = req.body;
        const user = await User.findByIdAndUpdate(
            req.user.id,
            { xp, lives, level, streak, loginDays },
            { new: true }
        ).select('-password');
        res.json({ user });
    } catch (error) {
        res.status(500).json({ message: "Server error" });
    }
};

exports.updateName = async (req, res) => {
    try {
        const { name } = req.body;
        const user = await User.findByIdAndUpdate(
            req.user.id,
            { name },
            { new: true }
        ).select('-password');
        res.json({ user });
    } catch (error) {
        res.status(500).json({ message: "Server error" });
    }
};

exports.updateAvatar = async (req, res) => {
    try {
        const { avatar } = req.body;
        const user = await User.findByIdAndUpdate(
            req.user.id,
            { avatar },
            { new: true }
        ).select('-password');
        res.json({ user });
    } catch (error) {
        res.status(500).json({ message: "Server error" });
    }
};

exports.changePassword = async (req, res) => {
    try {
        const { oldPassword, newPassword } = req.body;
        const user = await User.findById(req.user.id);
        const isMatch = await bcrypt.compare(oldPassword, user.password);
        if (!isMatch) return res.status(400).json({ message: "Invalid old password" });

        const salt = await bcrypt.genSalt(10);
        user.password = await bcrypt.hash(newPassword, salt);
        await user.save();
        res.json({ message: "Password updated" });
    } catch (error) {
        res.status(500).json({ message: "Server error" });
    }
};