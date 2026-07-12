const fs = require('fs');
const path = require('path');

// Simulate a browser environment
global.window = global;
global.ACHIEVEMENTS = [];
global.GAME_DATA = {};
global.LIFESTAGE_CONTEXTS = {};
global.LIFESTAGE_EXAMPLES = {};
global.JUNGLE_STORY = {};

function loadAndEval(filePath) {
    console.log(`Processing and executing ${filePath}...`);
    let code = fs.readFileSync(filePath, 'utf8');
    
    // Replace const/let definitions of global objects with direct assignments so they write to global
    code = code.replace(/const ACHIEVEMENTS\s*=\s*\[/, 'global.ACHIEVEMENTS = [');
    code = code.replace(/const GAME_DATA\s*=\s*\{/, 'global.GAME_DATA = {');
    code = code.replace(/const LIFESTAGE_CONTEXTS\s*=\s*\{/, 'global.LIFESTAGE_CONTEXTS = {');
    code = code.replace(/window\.LIFESTAGE_EXAMPLES\s*=\s*\{/, 'global.LIFESTAGE_EXAMPLES = {');
    code = code.replace(/window\.JUNGLE_STORY\s*=\s*\{/, 'global.JUNGLE_STORY = {');
    
    // Execute the code directly in Node's global context
    eval(code);
}

try {
    loadAndEval('temp_gitquest/data.js');
    loadAndEval('temp_gitquest/data-innovator.js');
    loadAndEval('temp_gitquest/data-lifestage.js');
    loadAndEval('temp_gitquest/data-commands.js');
    loadAndEval('temp_gitquest/data-practical.js');
    loadAndEval('temp_gitquest/data-story.js');

    // Compile into a bundle
    const bundle = {
        achievements: global.ACHIEVEMENTS,
        game_data: global.GAME_DATA,
        lifestage_contexts: global.LIFESTAGE_CONTEXTS,
        lifestage_examples: global.LIFESTAGE_EXAMPLES,
        jungle_story: global.JUNGLE_STORY
    };

    fs.writeFileSync('temp_gitquest/bundled_data.json', JSON.stringify(bundle, null, 2));
    console.log("\nSuccess! Bundled all GitQuest game data into temp_gitquest/bundled_data.json!");
    
    // Print stats
    console.log("Paths available in GAME_DATA:", Object.keys(global.GAME_DATA));
    for (const key of Object.keys(global.GAME_DATA)) {
        console.log(`Path [${key}]: ${global.GAME_DATA[key].levels.length} levels`);
    }
    console.log("Total achievements:", global.ACHIEVEMENTS.length);

} catch (err) {
    console.error("Error during bundling:", err);
}
