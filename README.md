# Nest & Quest  (OOP 101 Final Project - Team MaluPet, IT-2106)

A Java console game: answer coding missions, earn eggs, hatch and grow collectible pets.
Your pets wander around the fence on the home screen. Pixel-art eggs and pets (from the team's art sheet) pop up in a small window when you earn
an egg or hatch a pet. No screen? The game runs fine in plain text.

## Run it (JDK 11 or newer)
    cd NestAndQuest
    mkdir out
    javac -d out src/Main.java src/*/*.java
    java -cp out tools.AssetGenerator    (OPTIONAL - redraws the pets, eggs and UI pictures into assets/ and replaces the existing
                                    ones (including your pet pictures), so skip it if you want to keep the current art. The treats and map2 are not touched.)
    java -cp out Main              (window interface)
    java -cp out Main --console    (text version)
The game finds `assets/` automatically, so it works from VS Code or any folder you launch it from (saves go in `saves/` next to it).

## Program flow
Start -> Main menu -> Enter profile -> View missions -> Validate input -> Acquire rewards
-> Display achievements / eggs / pets -> Save & exit

## Features -> where they live
| Feature      | What it does                                                    | Code |
|--------------|-----------------------------------------------------------------|------|
| Logic Ladder | Questions get harder (Easy 10 / Medium 20 / Hard 30 pts); missions unlock by level | Mission, Question, QuestionBank |
| Quest Forge  | Finishing a mission rewards points, coins and an egg            | Player.completeMission, Reward |
| Prism Eggs   | Common / Uncommon / Rare / Legendary / Mythical; better score = better odds | Rarity, Reward.determineRarity |
| Buddy Bloom  | Hatch eggs, buy treats with coins, pets gain XP and levels      | Player.hatchEgg / feedPet, Pet.feed, Treat |
| Logic Ascend | Every 100 points is a level; each level gives a free egg        | Player.addScore |
| Two maps     | Map 1 Green Meadow = levels 1-16, Map 2 Frostpeak = levels 17-26 (click a node to play; cleared levels get a tick) | GameGUI.MAPS, AdvancedMissions |
| Tasks        | 33 tasks (clear Level N, clear a map, hatch pets, feed treats, reach a score ...). Press CLAIM to roll a random egg | Task, TaskBank, Player.claimTask |
| Map backgrounds | Each map has its own window background (Green Meadow = `ui/bg_meadow.jpg`, Frostpeak = `ui/bg_frost.jpg`); it stays behind the questions and rewards while you play that map | GameGUI.MAPS, Glass |
| Egg shop     | The shop has a Treats tab and an Eggs tab: Common 80, Uncommon 160, Rare 320, Legendary 700, Mythical 1500 coins (species stays a surprise until it hatches) | Rarity.getEggPrice, Player.buyEgg |
| Egg roll     | Claiming opens a roller: eggs slide past the arrow and stop on your prize | EggRoll |
| Pixel treats | The shop and pet screens show pixel-art treats (assets/treats/) | Treat.getSpriteFile |
| Pet effects  | Phoenix and Dragon breathe fire, Kitsune makes foxfire, Tiger slashes, T-Rex roars, Unicorn sparkles, Dog barks, Wolf howls, Spider shoots webs ... on the home screen (hover a pet) and on the hatch screen | PetEffects |

## Pets and eggs (16 pets)
| Rarity    | Pets                                         |
|-----------|----------------------------------------------|
| Common    | Monkey, Slime, Dog, Spider                   |
| Uncommon  | T-Rex, Wolf, Philippine Eagle, Tiger         |
| Rare      | Unicorn, Cerberus, Griffin                   |
| Legendary | Phoenix, Pegasus, Qilin                      |
| Mythical  | Kitsune, Dragon                              |

Map 1's board is `assets/ui/map.png` (a copy of your `map.jpg` with the grass margin made transparent; the original `map.jpg` is still there).

Pet pictures are `assets/<name>.png` and egg pictures `assets/<name>_egg.png` (spaces and dashes become `_`, e.g. `philippine_eagle.png`, `t_rex_egg.png`).
The Pets screen has two tabs: **My pets** (feed and level up) and **Collection** (all 16 pets - full colour once you own one, grey until then).
Walking pets bounce and kick up dust; flying pets (Phoenix, Pegasus, Philippine Eagle, Griffin, Dragon) hover and beat their wings.

## OOP concepts
- Classes and objects: Player, Mission, Reward, Pet, Question
- Methods: startMission, checkAnswer, generateReward, hatch, addPet, ...
- Encapsulation: private fields; lists are exposed as read-only views
- Inheritance: Slime, Dog, ... extend Pet; MultipleChoiceQuestion and TrueFalseQuestion extend Question
- Polymorphism: each Pet overrides makeSound() / showAbility(); each Question type checks answers its own way
- Abstraction: abstract Pet and Question, interface Rewardable
- Exception handling: InvalidAnswerException, NoEggAvailableException, InsufficientFundsException, save/load IOException
- Arrays / ArrayList: question options, egg inventory, pet collection, mission list
