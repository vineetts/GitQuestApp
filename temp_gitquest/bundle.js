const fs = require('fs');
const path = require('path');

// Simulate a browser environment for the scripts to load and run
global.window = {};
global.ACHIEVEMENTS = [];
global.GAME_DATA = {};

function loadScript(filePath) {
    console.log(`Loading ${filePath}...`);
    const code = fs.readFileSync(filePath, 'utf8');
    // Run the code in the global context
    const fn = new Function('global', code);
    fn(global);
}

try {
    // 1. Load core data
    loadScript('temp_gitquest/data.js');
    
    // 2. Load innovator path
    loadScript('temp_gitquest/data-innovator.js');
    
    // 3. Load lifestage personalisation data
    loadScript('temp_gitquest/data-lifestage.js');
    
    // 4. Load commands data (patches beginner/intermediate/expert/innovator with terminal-practice steps)
    loadScript('temp_gitquest/data-commands.js');
    
    // 5. Load practical exercises
    loadScript('temp_gitquest/data-practical.js');
    
    // 6. Load story-based exercises
    loadScript('temp_gitquest/data-story.js');

    // Prepare bundle
    const bundle = {
        achievements: global.ACHIEVEMENTS,
        game_data: global.GAME_DATA,
        lifestage_examples: global.window.LIFESTAGE_EXAMPLES || {}
    };

    fs.writeFileSync('temp_gitquest/bundled_data.json', JSON.stringify(bundle, null, 2));
    console.log("Successfully bundled all GitQuest game data!");
    
    // Check some stats
    console.log("Paths available:", Object.keys(global.GAME_DATA));
    for (const key of Object.keys(global.GAME_DATA)) {
        console.log(`Path [${key}]: ${global.GAME_DATA[key].levels.length} levels`);
    }
    console.log("Total achievements:", global.ACHIEVEMENTS.length);

} catch (err) {
    console.error("Error during bundling:", err);
}
