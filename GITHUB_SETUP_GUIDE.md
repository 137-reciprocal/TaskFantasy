# 🚀 GitHub Setup Guide - Hogwarts Task Manager

**Complete step-by-step guide to push your project to GitHub**

---

## ✅ PREREQUISITES

Before starting, make sure you have:
- [x] GitHub account created (you have this!)
- [x] Git installed on your system
- [x] Project on your local machine

---

## 📝 STEP-BY-STEP GUIDE

### Step 1: Initialize Git Repository

Open terminal in your project directory and run:

```bash
cd /home/m/AndroidStudioProjects/tq
git init
```

**What this does**: Creates a new Git repository in your project folder.

**Expected output**:
```
Initialized empty Git repository in /home/m/AndroidStudioProjects/tq/.git/
```

---

### Step 2: Configure Git (If First Time)

If you haven't set up Git before on this machine:

```bash
git config --global user.name "Your Name"
git config --global user.email "your-email@example.com"
```

**Replace** with your actual name and the email associated with your GitHub account.

**To check** your current config:
```bash
git config --global user.name
git config --global user.email
```

---

### Step 3: Add Files to Staging

Add all your project files to Git:

```bash
git add .
```

**What this does**: Stages all files for commit (except those in .gitignore).

**To see** what will be committed:
```bash
git status
```

**Expected output**:
```
On branch main

No commits yet

Changes to be committed:
  (use "git rm --cached <file>..." to unstage)
        new file:   .gitignore
        new file:   README.md
        new file:   app/build.gradle.kts
        ... (many more files)
```

---

### Step 4: Create Your First Commit

Commit all the files with a message:

```bash
git commit -m "Initial commit: Hogwarts Task Manager v1.0.0

- Complete Android app with 4 themes and 12 factions
- Quest management with containers
- XP and leveling system
- Emergency mental health support
- Quick Entry natural language parsing
- Habit tracking with streaks
- Rewards and unlockables
- 100% offline, privacy-first
- Zero known bugs, production-ready"
```

**What this does**: Creates a snapshot of your project with a descriptive message.

**Expected output**:
```
[main (root-commit) abc1234] Initial commit: Hogwarts Task Manager v1.0.0
 XXX files changed, XXXXX insertions(+)
 create mode 100644 .gitignore
 create mode 100644 README.md
 ... (list of files)
```

---

### Step 5: Create Repository on GitHub

**Option A: Via GitHub Website** (Recommended)

1. Go to [github.com](https://github.com)
2. Click the **+** icon (top right)
3. Select **"New repository"**
4. Fill in the details:
   - **Repository name**: `hogwarts-task-manager` (or your preferred name)
   - **Description**: "A compassionate gamified task management app for neurodivergent users"
   - **Visibility**:
     - ✅ **Public** (if you want to share/showcase)
     - ✅ **Private** (if you want to keep it private)
   - **DO NOT** check "Initialize with README" (you already have files)
   - **DO NOT** add .gitignore (you already have one)
   - **DO NOT** choose a license yet (you can add later)
5. Click **"Create repository"**

**You'll see a page with setup instructions. Keep this page open!**

---

### Step 6: Connect Local Repository to GitHub

GitHub will show you commands. Use the **"push an existing repository"** section.

Copy the repository URL (looks like `https://github.com/yourusername/hogwarts-task-manager.git`)

Then run:

```bash
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPO-NAME.git
```

**Replace** `YOUR-USERNAME` and `YOUR-REPO-NAME` with your actual values.

**Example**:
```bash
git remote add origin https://github.com/johndoe/hogwarts-task-manager.git
```

**To verify** the remote was added:
```bash
git remote -v
```

**Expected output**:
```
origin  https://github.com/YOUR-USERNAME/YOUR-REPO-NAME.git (fetch)
origin  https://github.com/YOUR-USERNAME/YOUR-REPO-NAME.git (push)
```

---

### Step 7: Rename Branch to 'main' (If Needed)

GitHub uses 'main' as the default branch name. Make sure yours matches:

```bash
git branch -M main
```

**What this does**: Renames your current branch to 'main'.

---

### Step 8: Push to GitHub

Push your code to GitHub:

```bash
git push -u origin main
```

**What this does**: Uploads your code to GitHub and sets 'origin main' as the default upstream.

**You may be prompted for authentication**:

**Option 1: HTTPS (Username + Token)**
- Username: Your GitHub username
- Password: **NOT your GitHub password!** Use a Personal Access Token (see below)

**Option 2: SSH (If you have SSH keys set up)**
- No password needed if SSH keys are configured

**Expected output**:
```
Enumerating objects: XXX, done.
Counting objects: 100% (XXX/XXX), done.
Delta compression using up to X threads
Compressing objects: 100% (XXX/XXX), done.
Writing objects: 100% (XXX/XXX), XX.XX MiB | XX.XX MiB/s, done.
Total XXX (delta XX), reused XXX (delta XX)
remote: Resolving deltas: 100% (XX/XX), done.
To https://github.com/YOUR-USERNAME/YOUR-REPO-NAME.git
 * [new branch]      main -> main
Branch 'main' set up to track remote branch 'main' from 'origin'.
```

---

### Step 9: Verify on GitHub

1. Go to your repository page: `https://github.com/YOUR-USERNAME/YOUR-REPO-NAME`
2. You should see all your files!
3. Check that README.md displays properly
4. Verify the commit message appears

**🎉 Congratulations! Your project is now on GitHub!**

---

## 🔐 GITHUB AUTHENTICATION OPTIONS

### Option A: Personal Access Token (HTTPS)

**If prompted for password when pushing:**

1. **Generate Token**:
   - Go to GitHub → Settings (your profile)
   - Developer settings → Personal access tokens → Tokens (classic)
   - Generate new token (classic)
   - Give it a name: "Hogwarts Task Manager"
   - Select scopes: Check **repo** (full control)
   - Click "Generate token"
   - **COPY THE TOKEN IMMEDIATELY** (you won't see it again!)

2. **Use Token**:
   - When Git asks for password, paste the token
   - On Linux, you can save it with:
     ```bash
     git config --global credential.helper store
     ```
   - Next time you push, enter token once and it will be saved

### Option B: SSH Keys (More Secure)

1. **Generate SSH key** (if you don't have one):
   ```bash
   ssh-keygen -t ed25519 -C "your-email@example.com"
   ```
   - Press Enter to accept default location
   - Optionally set a passphrase

2. **Add to SSH agent**:
   ```bash
   eval "$(ssh-agent -s)"
   ssh-add ~/.ssh/id_ed25519
   ```

3. **Copy public key**:
   ```bash
   cat ~/.ssh/id_ed25519.pub
   ```
   - Copy the entire output

4. **Add to GitHub**:
   - GitHub → Settings → SSH and GPG keys
   - Click "New SSH key"
   - Paste your public key
   - Save

5. **Change remote to SSH**:
   ```bash
   git remote set-url origin git@github.com:YOUR-USERNAME/YOUR-REPO-NAME.git
   ```

6. **Push again**:
   ```bash
   git push -u origin main
   ```

---

## 📦 WHAT GETS UPLOADED

### ✅ **Included** (These will be on GitHub):
- All source code (.kt, .java files)
- All XML resources (layouts, strings, etc.)
- Documentation (.md files)
- Gradle build scripts
- AndroidManifest.xml
- .gitignore file
- Project configuration (some .idea files)

### ❌ **Excluded** (These are in .gitignore):
- Build outputs (APK, AAB files)
- Compiled code (.class, .dex files)
- Gradle cache and build folders
- IDE-specific files (most .idea files)
- Local configuration (local.properties)
- Keystore files (for security!)
- Log files

**Why?** Build artifacts can be regenerated. Only source code belongs in Git.

---

## 🔄 MAKING FUTURE UPDATES

### When You Make Changes

After editing code, follow these steps to update GitHub:

```bash
# 1. Check what changed
git status

# 2. Add changed files
git add .

# 3. Commit with a message
git commit -m "Add feature: New theme or Fix bug: XP calculation"

# 4. Push to GitHub
git push
```

**Commit Message Tips**:
- Start with a verb: "Add", "Fix", "Update", "Refactor"
- Be specific: "Fix XP calculation for procrastination bonus"
- Reference issues if applicable: "Fix #123: Theme switching bug"

### Common Commands

```bash
# See what changed
git status

# See file differences
git diff

# See commit history
git log --oneline

# Undo changes to a file (before commit)
git checkout -- filename

# Undo last commit (keeps changes)
git reset --soft HEAD~1

# Pull latest changes from GitHub (if working from multiple machines)
git pull
```

---

## 🎨 OPTIONAL: Make Your Repo Look Great

### Add Topics (Tags)

On your GitHub repo page:
1. Click the gear icon next to "About"
2. Add topics: `android`, `kotlin`, `jetpack-compose`, `adhd`, `mental-health`, `gamification`, `productivity`, `task-manager`, `open-source`
3. Save

### Add a License

1. On GitHub repo page, click "Add file" → "Create new file"
2. Name it `LICENSE`
3. Click "Choose a license template"
4. Select a license:
   - **MIT**: Very permissive, allows commercial use
   - **GPL-3.0**: Copyleft, derivatives must be open source
   - **Apache 2.0**: Permissive with patent grant
5. Fill in year and name
6. Commit

### Enable GitHub Pages (for documentation)

If you want to host your documentation:
1. Repo → Settings → Pages
2. Source: Deploy from branch
3. Branch: main, folder: / (root)
4. Save
5. Your docs will be at: `https://YOUR-USERNAME.github.io/YOUR-REPO-NAME/`

### Create a Nice README Banner

Consider adding:
- Screenshot of the app
- Feature badges
- Installation instructions
- Contributing guidelines

---

## 🐛 TROUBLESHOOTING

### Problem: "Permission denied (publickey)"

**Solution**: Use HTTPS instead of SSH, or set up SSH keys (see authentication section).

### Problem: "fatal: remote origin already exists"

**Solution**:
```bash
git remote remove origin
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPO-NAME.git
```

### Problem: "Updates were rejected because the remote contains work"

**Solution**: Pull first, then push:
```bash
git pull origin main --rebase
git push origin main
```

### Problem: "Large files" warning

**Solution**: Remove large files from staging:
```bash
git rm --cached path/to/large/file
echo "path/to/large/file" >> .gitignore
git commit -m "Remove large file"
```

### Problem: Accidentally committed sensitive file (API key, password)

**Solution**:
1. Remove from Git history (dangerous!):
   ```bash
   git filter-branch --force --index-filter \
     "git rm --cached --ignore-unmatch path/to/sensitive/file" \
     --prune-empty --tag-name-filter cat -- --all
   ```
2. Force push:
   ```bash
   git push origin --force --all
   ```
3. **Immediately** revoke/change the exposed credentials!

---

## ✅ QUICK REFERENCE CHEAT SHEET

```bash
# One-time setup
git init
git config --global user.name "Your Name"
git config --global user.email "you@example.com"
git remote add origin https://github.com/USER/REPO.git

# Regular workflow
git status                          # Check what changed
git add .                           # Stage all changes
git commit -m "Your message"        # Commit changes
git push                            # Upload to GitHub

# Branching (for features)
git branch feature-name             # Create branch
git checkout feature-name           # Switch to branch
git checkout -b feature-name        # Create and switch (shortcut)
git merge feature-name              # Merge branch to main
git branch -d feature-name          # Delete branch

# Viewing history
git log                             # Full history
git log --oneline                   # Compact history
git log --graph --all               # Visual graph

# Undoing things
git checkout -- file.txt            # Discard changes to file
git reset HEAD file.txt             # Unstage file
git reset --soft HEAD~1             # Undo last commit (keep changes)
git reset --hard HEAD~1             # Undo last commit (discard changes)

# Remote operations
git pull                            # Download changes from GitHub
git fetch                           # Download without merging
git clone URL                       # Copy a repository
```

---

## 🎯 NEXT STEPS AFTER UPLOADING

### 1. **Share Your Work**
- Add link to your resume/portfolio
- Share on social media
- Post on Reddit (r/androiddev, r/ADHD)
- Add to your LinkedIn

### 2. **Set Up Continuous Integration** (Advanced)
- GitHub Actions for automated builds
- Automated testing on push
- Code quality checks

### 3. **Accept Contributions** (If Open Source)
- Create CONTRIBUTING.md
- Add code of conduct
- Set up issue templates
- Review pull requests

### 4. **Track Issues**
- Use GitHub Issues for bugs
- Create milestones for versions
- Label issues by priority/type

### 5. **Release Management**
- Create releases/tags for versions
- Attach APK files to releases
- Write changelogs

---

## 📞 NEED HELP?

**GitHub Docs**: https://docs.github.com/
**Git Docs**: https://git-scm.com/doc
**Git Tutorial**: https://learngitbranching.js.org/

**Common Questions**:
- [GitHub Authentication](https://docs.github.com/en/authentication)
- [Managing Remote Repositories](https://docs.github.com/en/get-started/getting-started-with-git/managing-remote-repositories)
- [GitHub Flow](https://guides.github.com/introduction/flow/)

---

## 🎊 YOU'RE READY!

This is your complete guide. Follow the steps in order, and you'll have your project on GitHub in minutes.

**Your project is awesome and deserves to be shared!** 🚀

---

**Created for: Hogwarts Task Manager**
**Last Updated: November 2024**
**Status: Ready to Use** ✅
