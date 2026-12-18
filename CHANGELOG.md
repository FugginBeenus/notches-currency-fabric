# Changelog

## 0.15.0: Banker tabs, loan letters and a movable balance HUD

Bankers get tabs and can lend from a faction's bank, players can ask for bigger loans by letter,
and the balance coin can move, hide, or be turned off by the server. Admins get a coin drops file
and two new `/eco` tools, and many screens fit better on small windows. The new economy settings
start turned off.

### Banks and loans

- **Banker tabs**: a Banker NPC opens the bank with tabs for your **Account**, your **Loans** (when
  loans are on) and your faction's bank (when faction banks are on).
- **Faction bank NPCs**: a **Faction bank** switch on the NPC editor's Role tab, off by default.
  Only admins and the faction's founder can change it. With it on, the NPC's admin shop sales and
  buybacks, dialogue Pay and Charge coins, and Banker loans go through its faction's bank instead of
  the treasury. An NPC set to a House uses the House bank. When the NPC gets a new faction, it uses
  the new faction's bank.
- Faction loans are for members only, one lender at a time, and repayments with interest go back
  to the bank. The loan screen shows who lends and how much the bank has.
- **Loan terms per Banker**: each Banker can have its own limit, days and interest, set with
  **Loan terms** on the Role tab. Admins can set them on any Banker, and a founder on a Banker that
  uses their faction bank. A founder's terms work only while the Banker uses the faction bank.
- **Loan requests** (a setting, off by default): **Ask for more** on the Loans screen asks for more
  coins or more days than the lender gives at once. Faction applications reach the founder as a
  **Loan Application** letter in the mail. Server applications go to admins in chat.
- Lenders approve or decline with an optional message, from the letter, the **Loan applications**
  button on the bank's Faction tab, `/loan requests`, or the **[Review]** link when they join.
- Or the lender changes the amount, days or rate and sends an offer. The player gets a **Loan
  Offer** letter with the coins inside and picks Accept or Decline. One round only.
- An approved loan comes inside a **Loan Approved** letter. The coins are held when it is approved,
  and the loan timer starts when the player collects them.
- Each letter goes away when its job is done. A player has one application or one loan at a time,
  and waits 2 minutes between applications.
- Applications and offers with no answer end after 3 days, and approved letters nobody opens after
  7 days. Both are settings. The coins go back to the lender, and the player gets a letter.
- A Banker's waiting applications move with it when it gets a new faction, or when its Faction bank
  switch is turned on.
- When a faction is disbanded or a House ends, its waiting applications and offers end, and their
  coins go back to the bank first. Loans owed to a House move to its faction. Loans owed to a
  disbanded faction are owed to the server.

### Balance HUD

- **Balance position**: Auto, a corner or an edge, with X and Y offsets.
- **Drag to move**: drag the coin to a new spot. Arrow keys move it 1 pixel and Shift moves it 10.
  A drop near the Auto spot goes back to Auto.
- A **Toggle Balance HUD** key, with no key set at first.
- **Balance HUD on this server**, in World and HUD: a server switch that turns the coin off for
  every player. `/balance` still works.

### Admin

- **Mob coin drops file**: `config/notchcurrency/coin_drops.json` sets which mobs drop coins, the
  chance and how many. It starts with the old drops: Wither, Warden, Elder Guardian, Evoker and
  Piglin Brute. Mobs from other mods and other loot tables work too. A line with a mistake is
  skipped and the log says why, and a deleted file comes back with the defaults.
- A **Mob coin drops** switch in Money > Economy, on by default.
- `/eco set` works on offline players who joined the server before.
- `/eco reset` shows what a reset does and changes nothing. `/eco reset confirm` sets every
  player's balance to 0, offline players too. Faction banks, the treasury and loans do not change.

### NPCs, shops and quests

- A **Mailbox NPC** opens the mail screen with the Inbox and Outbox, instead of only collecting.
- **Shop sorting**: shop order, low price or high price, with a sort button next to the page
  arrows. Rows with no coin price go last. The page arrows always show, so the NPC picture keeps
  its size.
- The Quest Designer and Quest Log sort by when added or A to Z.
- **Has item: Held**: Has item conditions get a **Held** button in the Dialogue Studio and in
  Reactions. It saves the exact item in your hand, with its name and enchantments, and then only
  that item counts.

### Fixes

- The mouse jumped to the middle of the screen when one menu opened the next, in the Shop Manager,
  the Bounty Board, the Auction House and the Faction Board.
- The inventory got stuck after a Faction Board changed its faction.
- On 1.21.1, server messages could run out of order. The Mailbox showed the wrong To name and an
  old player list.
- On 1.20.1 and 1.21.1, the chat box hid the balance coin. Now the coin draws under the chat.
- The balance coin covered air bubbles and a mount's hearts. Now it moves up for them, and on
  1.21.11 and newer it makes room for other mods' bars that use Fabric's bar stack.
- A long item name and the balance coin overlapped. Now the coin hides until the name fades.
- The settings groups were cut off on a small window. Now the GUI gets smaller so they fit.
- Tall screens like the Quest editor did not fit on a small window. Now the GUI gets smaller.
- Long names ran out of their screens: shop and NPC names, faction names, dialogue answers and the
  coin name. Now they end in "...".
- On 1.20.1 and 1.21.1, item icons showed through pop-ups like Place a Bid, My Listings and the
  Sort by list.
- The auction listing fee overlapped the duration text.
- Reaction rows covered each other and the buttons under them.
- Config tooltips did not wrap on a small window.
- Small text fixes on the Animation editor, Mail, Trade and NPC model screens.
- A Has item condition with an amount of 0 always passed, even with no item.
- The Reactions screen cleared the action and condition boxes when a menu opened.
- The Dialogue Studio showed Item id: on In faction conditions.
- The Reactions value box was wider than its frame.
- On 1.20.1, an opened parcel stayed in your hand in creative mode.

The wiki covers all of it: loans and letters on the Money Sinks and Faucets page, faction bank NPCs
on the Admin page, the balance HUD on the Currency System page, and the coin drops file on the World
Events page.

Servers and players should update together.

## 0.14.0: Faction banks, Houses and text styles

Factions get banks, Houses and their own board, villages get Bounty Boards, and names, signs and
dialogue can use MiniMessage styles. The new economy settings start turned off.

### Factions

- **Faction banks** (a setting, off by default). Join fees go into the faction's bank. The
  Recruiter NPC gets a Bank page: members see the balance and deposit, and the founder and admins
  withdraw. `/faction bank` deposits, withdraws and pays, and `/faction admin bank` checks or
  changes any bank. A disbanded faction's bank pays out to its founder. Bank money stays out of
  `/baltop`, wealth tax and interest.
- **Houses** (a setting, off by default): small groups inside a faction, with their own name,
  leader, join fee and bank. Only the founder and admins make Houses, end them and pick a leader.
  Joining a House also joins its faction. The Recruiter gets a Houses page, and an NPC can recruit
  for one House. `/faction house` has list, join, leave, bank, create, leader and disband.
- **The Faction Board**: a Bounty Board with cloth and a banner in the faction's color. Founders
  claim one by right-clicking it, and admins pick its faction from a list. Faction quests can live
  on the board with Show on: NPC / Faction Board in the Quest Designer.
- With banks on, the faction bank pays the board's jobs and sets the coins aside when a job is
  taken. Members can post their own requests, paid from their wallet, or from the bank for
  founders and admins.
- A board set to a House gets a light banner, and only that House's members take its jobs. The
  House bank pays House jobs.
- Name a House in a quest's Who or a dialogue check to make it House only.
- Leaving or disbanding a faction drops its board jobs and refunds what was held. Ending a House
  refunds its jobs and moves its bank to the faction bank.
- Tab fills in faction and House names in `/faction` commands.

### Bounty Boards

- **Villages**: every new village gets a Bounty Board next to its bell, modded villages too. It has
  its own setting, on by default. The `notchcurrency:village_board_ground` block tag lets
  datapacks add modded paving.
- **A recipe**: logs, an emerald, paper, a book and sticks.
- **An example datapack**: the mod now writes a ready-to-use datapack with the default bounties,
  loot crates and cosmetics offers to `config/notchcurrency/examples/`. Copy it into a world's
  `datapacks` folder and edit it there. The wiki's Configuration page lists every field.

### Text styles

- **MiniMessage tags** work in NPC names, subtitles, talk lines, floating signs, dialogue and shop
  titles: `<bold>`, `<#ff8800>`, `<gradient:red:blue>` and more. Old `&` codes still work, also
  mixed with tags.
- Tags don't count against length limits. A name can show 48 letters and a shop name 32.
- Only admins can save click tags. For other players, and for share codes or presets they load, a
  click tag stays plain text.
- **Text tags** setting in World and HUD, on by default. Off shows tags as plain text. The server
  sends its choice to players when they join.
- The library is bundled under the mod's own package name, so it can't clash with other mods that
  carry it.

### NPCs

- **Sound lists**: up to 8 sounds per sound slot, played at random, all at once or in order. A
  sound browser with names, categories, search and previews, and a play button on each row.
- **Owner locks**: 15 switches in the config for what NPC owners can change in the editor, each
  with a LuckPerms node. Locked parts fade and show a Locked tag, and the server refuses locked
  changes. Owners can be allowed all roles, Shop only or none.
- **Max NPCs per player** (a setting, off by default). Admins and the `notchcurrency.npc.nolimit`
  node have no limit.
- **NPC crafting** (a setting, off by default, for single player only or everywhere): an armor
  stand and 4 emeralds make a blank NPC.
- **Pick Up keeps a shop**: a shop NPC keeps its shop, listings and stock, and placing it again
  opens the same shop. A player who places a packed NPC owns it, and its admin-only actions are
  removed.
- Charge coins is now admin-only, like Pay coins, so player NPCs can't take coins from people
  walking by.

### Trading

- `/trade` works at any distance, even from another world.
- An unanswered invite ends after 60 seconds, and `/trade cancel` takes it back or ends an open
  trade.
- The Mailbox **Trade** button is grey until the other player is within 10 blocks, with a tooltip
  that says why.
- **Live trading** setting in Money, on by default. Off stops `/trade` and the Mailbox Trade button.
- The audit log lists the items each player gave in a live trade or a trade offer.

### Money and settings

- **Loans need treasury money** (a setting, off by default). Loans come out of the treasury and are
  refused when it runs low.
- The settings screen has groups down the left side and bold section titles.
- In single player, admin-only messages say to turn on cheats.

### Fixes

- The player who sent a trade invite could accept it for the other player.
- Quests, Animations and Particles did nothing for players who aren't admins. They now show a lock,
  and the server says why.
- A shop listing for an item with a long name would not open its edit screen.
- On 26.3, a part of an imported model with no keyframe at 0 seconds swung past its pose at the
  start of each loop.
- The faction name on the Recruiter was invisible on 1.21.11 and newer.
- Recruiter mottos over 32 letters failed to save.
- Bounty and Ledger Boards now drop when broken with an axe.
- Choice settings in the config show plain names.

### Removed

- `/npc setrole adminshop`, which pointed at the old admin shop system.

The wiki covers all of it: Houses and banks on the Admin page, text formatting on the NPCs page, and
a datapack guide on the Configuration page.

Servers and players should update together.

## 0.13.4: Shop fixes

Two fixes for servers that run their shops through NPCs.

### Fixes

- **No more shop limit.** Everyone can now have as many shops as they like. Before, there was a cap
  of 3.
- **Admins can buy from admin shops.** Before, clicking an admin shop as an admin always opened the
  Shop Manager, so you could never buy there. The Shop Manager of an admin shop now has a **Shop**
  button that opens the buy screen players see.
- **Admin shops no longer pay rent.** The Shop Manager already said so, but when shop rent was
  on, admin shops were still charged, and could freeze or close if the rent went unpaid.

### Clearer docs

- **What an admin shop is**: a normal shop with its **Admin** switch on. It has endless stock and
  endless coins, and nobody is paid. The wiki's Shops page now explains it in full, and the old
  admin shop commands are gone from the docs, since that system was replaced.

Servers and players should update together.

## 0.13.3: Minecraft 26.3

Notch Currency now runs on Minecraft 26.3. This release also fixes APP.ly on 26.3 and a Bounty
Board layout bug.

### Minecraft 26.3

- **A new jar for 26.3**: `notchcurrency-0.13.3+26.3.jar`. Like the other versions, it needs Fabric
  API and GeckoLib.
- Keys and clicks work with the new keyboard and mouse system in 26.3.

### Fixes

- **APP.ly on 26.3**: his head no longer spins and his eyes no longer stretch each time his idle
  starts over. This came from a bug in GeckoLib 5.5.7.
- **APP.ly's head door** now opens all the way in his battery animation on 1.20.1 and 1.21.1, the
  same as on the other versions.
- **Bounty Board**: the rows of taken bounties no longer run into the page buttons when an admin
  lowers the bounty limit.
- A bounty limit above 5 in the config file now counts as 5, because the board shows 5 rows. Before,
  bounties past the fifth were hidden.

### For model makers

- On 26.3, give every animated part of a custom NPC model a keyframe at 0 seconds. The NPCs page on
  the wiki explains why.

Servers and players should update together.

## 0.13.2: Player bounties and permissions

Players can post their own bounties now, servers can hand out admin rights with LuckPerms, and a
server bank can keep the money that used to vanish. The new economy settings start turned off.

### Player bounties

- **Post your own bounties** at a Bounty Board: a monster to hunt or an item to collect, with a
  reward in coins, an item, or both. Pick the monster from a list you can type to search.
- The reward is held until someone finishes the job, so player bounties move money between
  players and never make new money.
- One hunter at a time can work on a player bounty. Items handed in go to the poster, by mail if
  they are offline.
- Take a bounty down while nobody is on it to get the reward back. If nobody finishes it in time,
  the reward comes back on its own.
- **PvP bounties** put a price on another player's head. The hunter who takes it and kills that
  player gets the reward. They have their own setting.
- Set **Live bounties on the board** to 0 to show only bounties that players post.

### Permissions

- **Works with LuckPerms**, or any mod that uses the Fabric Permissions API. Without one, nothing
  changes.
- One admin permission per area, from the economy to NPCs, covers that area's commands and its
  admin powers in game. Ops keep all of them.
- Every player command has a permission that everyone has, so a server can take one away.
- Admins can make an NPC need a permission before players can use it.
- The full list is on the wiki's Admin page.

### Server bank and factions

- **Treasury**: money that would vanish, like taxes, fees and rent, goes to a server bank instead.
  It can also be the house for gambling and pay out rewards. Admins check and spend it with
  `/eco treasury`.
- **Permanent faction membership**: once players join a faction, they stay. Admins can still move
  people with `/faction admin`.

### NPCs, shops and mail

- A **Transfer** button on the NPC editor's Manage tab gives an NPC, and its shop, to another
  player. They have to accept.
- `/shop admin transfer` now moves the shop's NPC as well.
- Players without a mailbox get a **[Collect]** button on mail notices.

### Fixes

- On 1.21.11 and newer, every NPC with a player skin showed the same skin.
- The Goodbye line never showed for NPCs that only talk. It now plays when you close the window,
  when the talk ends, or when you walk away.
- Offline auction sellers now get paid. Before, a sale could pay nobody when the buyer had room in
  their inventory. The money now arrives by mail.

Servers and players should update together.

## 0.13.1: Paper notes

The Bounty Board screen is rebuilt so it looks like part of Minecraft, made from the game's own
materials.

- **Notes are real pages.** Each one is made from the game's book page, with torn edges, small
  tears and a folded corner. Every note tears differently.
- **Notes follow your texture pack.** The paper and the folded corner come from your pack's book,
  and the edge and text colours are read from it too. The frame and cork come from your pack's
  stripped oak and brown concrete powder.
- **Four bigger notes per page**, each with its type (Wanted, Help wanted, Delivery, Message or
  Scouting), who posted it, the reward and the time left. If a long task leaves no room for the
  name, hover the note to see it.
- **A thin oak frame and a shaded cork backdrop** replace the plank board.
- **A solid TAKE stamp** shows when you hover a note, or a red FULL when you are already carrying
  all the bounties you can.
- **The page arrows moved to the bottom** of the board, under your bounties.

Servers and players should update together, because the board now sends four notes per page.

## 0.13.0: The new look

Every screen in the mod got a new coat of paint, shops and NPCs got signs to put their names on,
and the mailbox comes in every wood. Under that sits a pile of fixes, including one that kept
custom NPC models, NPC sounds and custom coin art from loading on 1.21.11.

### A new look

- **Title plates that fit the screen.** Steel for builder tools, brass for the bank, a light-up
  marquee for the games, a stamp for mail, parchment for quests, and wood for shops.
- **The slot machine, coin flip, mailbox, bounty board and ATM screens look like their blocks.**
  The mailbox screen uses the wood of the mailbox you opened.
- **Bounty notes are pinned to a cork board.** Click a note to take it. The notes slide and swing
  when you turn the page.
- **Money shows as the real coin on a dark field**, so a custom coin shows there too. Price boxes
  in shops, the Auction House and the trade screens use the same coin field.
- **Page bars on every list that has pages**, in place of the old scroll bars, and a white line
  under the active tab.
- **Waiting badges** for mail on the Inbox and Outbox tabs, uncollected money in the Shop Manager,
  and finished bounties.
- **A SOLD OUT stamp** on empty shop listings.
- The NPC editor's Talk tab is grouped into labelled boxes.
- The settings screen got real ON/OFF buttons, clearer value boxes, and a background on 1.21 and up.
- The coins floating above the ATM bob and spin, each on its own timing.

### Signs and name plates

- Shop owners pick a sign for their shop's name with the **Sign...** button in the Shop Manager.
- NPC builders pick the plate an NPC's name sits on in its talk window, on the Name tab of Appearance.
- **32 signs** come with the mod, including Copper, Cherry, Chalkboard, Ribbon, a flickering Neon
  and a twinkling Mystic, and a Painted sign in all 16 dye colours.
- Signs are pictures, so a resource pack can add more. The wiki shows how.

### Mailboxes in every wood

- Oak, spruce, birch, jungle, acacia, dark oak, mangrove, cherry, bamboo, crimson and warped.
- A smaller, simpler mailbox made from Minecraft's own textures. Placed mailboxes keep working and
  just change their look.
- New recipe: five planks around a red dye, with a log of the same wood underneath.
- Axes break mailboxes faster, and each wood makes its own sound.

### Auction House

- The brass plate, new button icons, the shared page bar, and tooltips on the refresh and help
  buttons. List an Item and Place a Bid got the same treatment.
- Place a Bid shows the current and next bid as coins, and you type your bid in a coin field.
- **Rarity follows how valuable an item is.** Diamonds are Rare, netherite and Elytra are Epic, and
  an enchanted item goes up one step instead of two. The mod's own items have rarities now too:
  the Heart Crystal is Epic, a crate's rarity matches its name, and so on.

### Trading

- The trade screens got the brass plate, coin fields, and a Ready mark for both players.
- If either player changes the trade after the other confirmed, both confirms clear.
- Hover the other player's coin amount to see the exact number when it is shortened.

### Fixed

- On 1.21.11, custom NPC models, NPC sounds and custom coin art did not load. Packs already built
  on your computer rebuild by themselves.
- Amounts over 32,767 showed wrong on the slot machine, coin flip, loan, raffle, enchanter, auction
  listing, trade and shop screens.
- With My Listings open, a click on an item behind the popup could still buy it.
- The HUD coin and the bounty tracker's icon drew over chat messages. On 1.21.11 and up, the whole
  balance, route and bounty tracker HUDs did. Chat stays on top now.
- Renaming the coin did nothing until you turned its resource pack on by hand, and a renamed coin
  still said "coins" in five places.
- Claiming one auction listing with `/ah claim <id>` showed up in `/receipts` as "unspecified".
- Text typed into the settings search box did not show.
- A fifth offer of your own hung off the Trade Offers window, and offers six to ten could not be
  reached.
- On a new shop listing, Shift-click put items in the stock bin before the listing existed.
- The Appearance screen was blurred on 1.21 and up.
- Switching mailbox tabs threw the mouse to the middle of the screen.
- Plenty of spacing: page arrows a pixel off center, names that touched the bottom of their signs,
  the Raffle prize text, the Trade screen coin fields, and buttons that hung out of their rows.
- The bounty tracker started too big and too dark. It now starts at 60% size and 25% opacity.

### Also new

- Admins see a **?** on the Cosmetics shop with the steps to add cosmetics, and a cosmetic file
  with `"enabled": false` is hidden, so the two built-in examples can be turned off.
- The Raffle screen's Claim prize and Redeem ticket share one row and grey out when you can't use
  them.

### Removed

- The iron mailbox recipe.
- The balance HUD no longer hides itself for 10 seconds after a long chat message.
- Old unused pictures and an auction screen that nothing could open.

## 0.12.6: Talk bubble

- The talk bubble over an NPC's head only showed on 1.20.1. Minecraft flipped the way
  camera-facing text is mirrored in 1.21, so on every newer version the bubble faced away from
  you and was culled. It now uses the same maths as a name tag on each version.

## 0.12.5: Sounds and particles

An NPC can now make noise, and it can glow. Both come with a way to bring in your own files and
share them with a whole server.

### Sounds

**Talk tab, then Sounds.** Six slots: a **voice**, an **ambient** sound on a timer, and sounds for
**hurt**, **death**, **step** and **angry**. Pitch shifts all of them at once, so one villager noise
becomes a whole cast.

The ambient sound has a gap and a mode. **Exact** plays on the dot, for a blacksmith at an anvil.
**Random** wanders, for chatter. The boxes fill in as you type, and a typo is refused in chat
instead of saving silently.

**Your own sounds.** Drop an `.ogg` in a folder, name it, done. It is `notchcurrency:yourname` from
then on. On a server an operator's import goes up at once and everyone else gets it on their next
join. Nothing is pushed to players already online, on purpose.

### Animations on a timer

**Pose tab, Now and then.** A second animation that plays once on a timer, exact or random, then
drops back to the idle loop. Set it and the anvil sound to the same gap and the swing lands with the
clang. They used to drift apart. They do not any more.

### Particles

**Manage tab, then Particles.** Build an effect from up to four layers, six shapes, spin and rise,
and give it to any NPC to wear all the time or fire from any reaction, dialogue choice or quest.

Every effect is drawn on your own game with a one tick lifetime, so a ring of glyphs holds together
and turns as one thing, and moving it costs the server nothing.

Minecraft's own particles are all there with plain names, sorted into groups, with a picture when
you hover. A few of them ignore where you put them, so there are **seven tame versions of ours**
that wear the same pictures and behave. And **eight slots for your own PNGs**, shared the same way
sounds are.

Four starter effects come with a fresh world: wizard, ghost, holy and cursed. Pull them apart.
On an older world, `/npcfx starters` adds them.

### Economy

A pass over the money side, looking for holes.

- **Shop buying is airtight now.** The server takes the quantity from the client, and it only
  checked that it was above zero. A hacked client could send a number so big the price wrapped
  around, and the shop handed over the items for nothing. Buying is capped at 256 per click, the
  price maths cannot wrap, and if the withdrawal fails the sale stops. The sell side already did
  all of this.
- **Loans have a debt ceiling.** An overdue loan grew 20% a cycle forever, so a player who left for
  two months came back owing millions. Interest and fees now stop at **3x the borrowing limit**.
  Config: **Debt ceiling**, 0 for the old behaviour.
- **Big payments ask first.** `/pay` for 10,000 or more shows a **[Confirm]** button. Click it, or
  run the same command again within 30 seconds. Config: **Confirm /pay above**, 0 to turn it off.
- **Starting balance.** A config option to hand every brand-new player a few coins on their first
  join. Off by default.
- **Savings interest.** A config option to pay every account a small percent of its balance on a
  timer, capped per payout. Off by default, it creates money.
- A balance can no longer wrap past the top of the number range.
- A listing with some stock left, but not enough for one sale, looked buyable and then did
  nothing when clicked. It now shows the red cross, and the tooltip says how many a sale needs.
  The owner's screen shows the same.
- APP.ly's battery swap (special_idle3) played some moves backwards: the head door swung into the
  head, he leaned back instead of forward, and an arm passed through his head. The X and Y turns
  in that one animation had their signs flipped in the conversion. Flipped back.
- APP.ly's random clips are weighted now: the flourish often, the doze rarely and only when no
  player is within 8 blocks, the battery swap rarest. They still need **Idle** set to **Lively**,
  which now says so on the button.

### Also

- A **fly ceiling** for NPCs with gravity off, on Stats & Abilities, next to the toggle.
- Three quiet guards keep particles from ever hurting a server: a 32 block range, a cap per shape,
  and a per player budget every tick.

## 0.12.0

The NPC becomes a storyteller. Quests, an animation maker, and a reactions system that can finally
tell one situation from another.

### Quests

A quest is a job an NPC hands out. **Manage tab -> Quests** to write one, then any NPC can give it
out by name, from a reaction or from a line of dialogue. Write it once, hand it out anywhere.

Five things a quest can ask for: **kill** something, **collect** something, **talk to** someone,
**go to** a place, or **deliver** items to someone. Every one of them pays coins, an item, or both.

Each quest says how it ends. **Pays now** settles the moment you do the thing, which is right for
"go say hi to the blacksmith". **Hand back** sends the player to an NPC, which is right for a story.
Whoever gave the quest accepts it back without any extra setup, so a hand-back quest works out of
the box.

Two ways to build a chain. **Needs** is a gate: the quest exists but is refused until another one is
finished. **Then** is a handoff: finishing one starts the next on the spot.

**Faction quests** are for guilds. Only members can take one, and faction mates within 48 blocks
share the progress, so three people clearing a cave all count the kills. Everyone gets their own
full reward.

`/quests` shows a player what they are on, with a hand-in button as a safety net if the giver has
gone. The tracker on screen wraps long text now, and servers can set its colours or turn its
progress bar off.

### The animation maker

**Manage tab -> Animations.** Build a loop of poses and any NPC can play it, either forever from the
Pose tab or once from a reaction, so a guard can wave when you talk to it and go back to standing.

It works the way an animation tool should. Keyframes sit **anywhere on the timeline**, not at fixed
spacing, so you can do a fast snap and a slow settle. A **dope sheet** shows a lane per body part, so
you can see which limb is keyed when and click straight to it. A keyframe **only holds the parts you
touch**; everything else slides between the keyframes either side, which is how Blockbench behaves
and the reason two limbs can move on different rhythms.

Every keyframe has **easing**, and new ones default to eased both ways, because nothing in life moves
at a constant speed and a linear wave reads as a robot.

A **mannequin** shows the frame you are editing, with a **ghost** of the previous pose behind it.
**Mirror** flips left and right, which halves the work on any walk cycle. And you can grab a limb on
the mannequin and drag it, rather than hunting for the right slider.

Blockbench models are untouched: they already animate through GeckoLib from their own file.

### Reactions that can tell situations apart

**Any action can carry a condition.** That is one small change with a large result: a single NPC can
now greet a stranger, nudge someone mid-quest, take the hand-in and thank them afterwards, all from
one screen with no dialogue tree.

Because both editors share the same actions, the Dialogue Studio got it for free.

New actions: **heal the player**, **give an effect**, **teleport** (same world or another, landing on
solid ground with room to stand), **give quest**, **turn in quest**, and **play animation**.

Two new triggers: **when an NPC is near**, for chatter between NPCs, and **when a quest is finished**.

An NPC that reacts to another NPC stops walking, turns to face them, and carries on afterwards. It
only fires with a player in range, so an empty town stays quiet.

### Dialogue pages can branch

A page can carry **two conditions**, and the NPC opens on the first page that matches. So one NPC has
a page per quest state instead of a button per state, and the greeting stops coming back once you
have taken the job.

More ways to gate a choice, too: faction, time of day, and experience level, alongside the quest
tests.

### One place for how an NPC looks

Seven settings that were scattered across three screens now live on one **Appearance** screen with
tabs. It also gained **tint**, **fade**, and a **hitbox** you can resize and see while you drag it.

### Shops

Admin shops are gone as a separate thing. They are **player shops with an admin flag**, which means
one shop system, one set of screens, and every player feature works on a server shop. Existing admin
shops convert themselves.

Along the way shops gained **restocking** on a game or real clock, a **cap on what one player can
buy**, prices that **drift with stock**, and the ability to **buy from players**, not only sell.

### Fixes

- **Tints and fades did nothing on 1.20.1 and 1.21.1.** The hook they used only exists from 1.21.11,
  so on the two older versions the code was skipped entirely and never told anyone.
- **Admins could not see admin-only actions on 1.21.11 and up.** The check asked whether the player
  was a server player, which is never true on the client, so it hid them from everyone.
- **1.20.1 crashed on any NPC** once animations landed, because the entity registers its fields in
  two places and the new ones went into one.
- The hitbox preview drew behind the model on older versions, the quest tracker sat under
  advancement toasts, and the new screens were washed out by the 1.21 menu blur.
- Item and mob fields **autocomplete as you type** now, so a typo cannot quietly save as Air.
- **NPCs showed up empty handed on 1.21.11 and up.** Armor and held items never reached the drawing
  step, so nothing an NPC wore or carried was visible.
- **Player skins never loaded.** On 1.21.11 the picture was built on the wrong thread; on 1.20.1 and
  1.21.1 the download hung up before the game could read it. A failed name also retried every frame
  until Mojang rate limited us, so it now waits a minute between tries.
- **A shop could not buy an item without also selling it.** It demanded a sell price first, so
  players had to spend coins to make a deal that pays coins. Buy-only rows read the right way round
  now instead of showing "free" and an empty stock count.

## 0.8.1

Small things, all aimed at the same problem: a street of NPCs reading as a row of identical
mannequins.

### Names and titles
- **Names take colour codes.** `&6Carol` is a gold name, using the same codes dialogue, signs and
  shop titles already understand. Nothing new to turn on, just type them in the name field.
- **A title under the name.** Blacksmith, Harbourmaster, Night Watch, whatever the NPC is for. It
  lives on the floating text screen with the sign, since one is text above the head and the other is
  text below the name. That screen is now called **Floating Text** and the Look tab button opens it.

### Voices
An NPC can be given a voice: a short sound when it is spoken to, and on every line it says. Twelve
vanilla voices to pick from, with a pitch control from 50% to 200% beside it.

The pitch is the part worth playing with. The same villager grunt at 70% and at 130% reads as two
completely different people, so a short list of voices and a slider gets you a whole cast. Cycling
through them plays each one, so you can hear what you are choosing. Talk tab, at the bottom.

### Schedules
- **A Stand entry can face a direction.** Pick a bearing and the NPC holds it once it settles, so a
  shopkeeper faces across the counter instead of whichever way it happened to arrive. It still turns
  to whoever talks to it and goes back afterwards.
- Marking a spot points the NPC back the way you came from, so marking a counter from the customer's
  side leaves the NPC looking at the customer.

If you built a Stand entry before this update, it has been quietly storing a direction all along and
never using it. It will start using it now, so a few NPCs may turn on their heels the first time you
load the world.

## 0.8.0

### Daily schedules
An NPC can now keep hours. Give it a list of times and what it should be doing at each, and it runs
its own day: asleep in a bed overnight, up and wandering before dawn, at the counter when the shop
opens, walking a round in the afternoon.

Moves tab, **Daily Schedule**. Each block of the day gets a start time, one of four things to do
(sleep in a bed, wander an area, stand at a spot, walk the patrol route), and a spot, which you mark
by right-clicking the world with the tool it hands you. The same tool you already use for patrol
routes, so there is nothing new to learn.

- **Opening hours, if you want them.** Turn *Keep opening hours* on and each block decides whether
  the NPC's role can be used, so a shop that is closed says so in words you write instead of opening
  at three in the morning. Leave it off and the schedule is pure choreography, with the shop open
  around the clock. Dialogue keeps working either way, so you can write closed-hours conversations.
- **Things that happen on the hour.** Any block can run actions as it begins: say a line, hand
  something over, charge or pay coins, run a command. This is how a shop restocks at opening and
  announces itself while it does.
- **It survives being left alone.** The schedule is worked out from the clock, so an NPC in an
  unloaded chunk costs nothing and cannot drift. Come back a week later and it is doing whatever it
  should be doing at that hour, with no catch-up and nothing to repair.
- Entries that still need a spot are marked, counted, and fixable in a couple of clicks with
  **Fix next**, which hands you the tool aimed at the right one.
- Schedules need a sunrise, so the screen says so plainly in the Nether and the End rather than
  letting you build a day that would never advance.

### Share an NPC as text
Presets have always saved NPCs to files, but those land in the server's config folder where no
player can reach them. An NPC could be copied anywhere inside one world and nowhere outside it.

A share code is just text. Copy it off an NPC, paste it onto another, and it carries the whole build:
look, pose, dialogue, reactions, gear. It travels however you already talk to people. The same text
is what a `.npc` file holds, so in single player you can hand over a file instead, and that route has
no size limit at all.

Codes coming in are treated as hostile input, since a code is the one thing in the mod written by a
stranger. A code that claims to expand into something enormous is refused rather than parsed, and
oversized pastes are turned away with a pointer to the file route rather than disconnecting whoever
sent them.

### Security
- Paying coins and giving items have been admin-only since 0.6.0, enforced by a sweep that skips any
  NPC already checked. That "already checked" mark travelled inside the NPC's config, so an
  operator's preset landing on an ordinary player's NPC kept its pay actions and was never looked at
  again, which is a coin faucet for the price of loading a preset. The mark is now stripped along
  with everything else world-specific, so a foreign config always gets checked on arrival.

### Fixes
- Sleeping NPCs lie in the bed properly, in the head half, instead of standing beside it or hanging
  off the end.
- A sleeping NPC stops turning to watch passers-by.
- A bed mined out from under a sleeping NPC wakes it rather than leaving it asleep on nothing.

## 0.7.1

No behaviour changes, and nothing moves or renames.

Em dashes are gone from the mod's writing. In-game text says exactly what it said before, with a
plain hyphen where the long dash used to be.

## 0.7.0

### Factions
A faction is a real thing on the server (name, colour, founder, members), and players join in person
rather than by command.

- **Recruiter NPC** (new role): shows the faction, with Join and Leave.
- Set an NPC to Recruiter and it offers to **found a faction** if you don't already run one: name,
  colour, motto, joining fee, open or closed. All editable later from the same NPC.
- The faction lives on the server and a recruiter only points at it, so **losing the NPC never costs
  you the faction**. Place another and point it at the same one. `/faction` works with no NPC at all.
- **NPCs take sides**: point one at a faction from the Role tab and it won't turn on its own people.
  *Fight rivals* takes on other factions while leaving the unaffiliated alone.
- Dialogue gains an **In faction** requirement.

### Floating signs
Up to four lines hovering above an NPC: price boards, titles, welcomes. Colours and the
`%player%`/`%npc%`/`%balance%` placeholders work, and the balance shown is the reader's own.

### NPC combat
- **Protect owner**: fights whoever its person is fighting, both directions.
- **Fight monsters** without needing the Guard behaviour, so followers are useful in a fight.
- All combat options grouped on the Moves tab instead of split across two screens.

### Fixes
- Mobs used as NPC models animate again. Walking and attacking were frozen.
- Modded mobs that never spawn naturally now appear in the model picker.
- The Basic role no longer says the NPC has no job.
- Per-axis NPC size, set from the Move & Rotate panel; the floating name can be nudged up or down.
- Coin and item payouts are cleared from NPCs whose owner isn't an operator. 0.6.0 only did that when
  an NPC was next saved, so older dialogue kept paying out.

## 0.6.0

### NPC Reactions
NPCs can now react to things that happen to them, not just to a dialogue choice being clicked. Editor →
Manage → **Reactions**, then pick a moment and say what should happen:

- **When talked to**: before any dialogue or shop opens
- **When a player comes near**: once as they arrive, re-arming when they leave (range is adjustable)
- **When hurt**: even if the NPC is protected from the damage
- **When killed**, and **when it kills something**

Each moment can run up to five actions: say a line, pay or charge coins, give an item, or run a command.
Lines support the same `%player%`/`%npc%`/`%balance%` placeholders and `&` colours as dialogue. Reactions
travel with the pick-up item and with presets, so a greeter you build once can be stamped anywhere.

"Say a line" is available as a dialogue choice action too.

### Security
- Actions that create value (**paying coins** and **giving items**) now require operator permission,
  the same as the command actions. Previously any NPC owner could write a dialogue choice that paid the
  player who clicked it, which is an unlimited money supply on a public server. Charging coins is
  unchanged and still available to every shop owner.

## 0.5.4

### Fixes
- Purchase messages now say how many items you actually bought. After the 0.5.3 fix the buyer and the
  seller were both told "1x" no matter how big the listing's stack was, and the listing's sold counter
  was under-counting to match.

### Performance
- With an animation pack installed (Fresh Animations, Fresh Moves), NPCs more than 28 blocks away now
  render on a model layer the pack doesn't touch, so a crowd stops paying for animation you can't see
  at that range. Nearby NPCs are animated by the pack exactly as before, and nothing changes for players
  without one.

## 0.5.3

### Fixes
- **Shops now sell the whole stack the listing shows.** A listing of 32 sculk sensors for 15 coins was
  charging the full 15 but handing over a single item, and only taking one off the stock. Both game
  versions were affected. Listings that sell single items are unchanged.
- Removing a listing with more than a stack of items in it returns all of them. It used to stop at 64.
- Shift-clicking a listing buys whole stacks of it instead of loose items.

### Performance
- Crowds of NPCs are much lighter to render: the skin's outer layer is dropped past 20 blocks and
  floating names past 32, so a village full of NPCs costs closer to what ordinary mobs do.

## 0.5.2

### Fixes
- The waystone teleport fee now shows the coin in front of the price, drawn from the actual coin item,
  so it picks up custom currency art. It was rendering with no coin at all in 0.5.1.

## 0.5.1

A tester-feedback patch on top of 0.5.0.

### Fixes & polish
- NPCs hold still and face you while you're interacting with them, instead of wandering off mid-conversation
- Statue-posed NPCs stay frozen even with animation packs (Fresh Animations / Fresh Moves) installed.
  Other poses still get animated by the pack, so NPCs keep their life
- Waystone teleport fees now appear in a hover tooltip on each destination (the dimensional fee on
  cross-dimension trips); this also fixes the fee not showing at all on 1.21
- The NPC model picker no longer hitches on large modpacks. Previews build as you scroll to them
  rather than all at once

## 0.5.0

The multi-version release: the mod now ships for **Minecraft 1.20.1 and 1.21.1** from one codebase,
plus a round of tester-requested features.

### Multi-version
- Full 1.21.1 port. Every feature works on both versions; download the jar matching your game
- One shared codebase (Stonecutter), so future fixes and features land on all supported versions

### NPCs
- **Equipment screen rework**: shop-style layout with a live NPC preview (gear shows on the model
  the moment it's equipped), plus hover hints on every slot
- **Trinkets integration** (optional): eight accessory slots on NPCs when the Trinkets mod is
  installed; contents persist with the NPC

### Integrations
- **Waystones**: each destination in the waystone selection menu now shows its teleport fee, with
  the dimensional fee on cross-dimension trips

### Fixes & polish
- The balance HUD ducks out of the way of long chat messages (1.21)
- On 1.21, NPC nameplates sit at the standard height (the pose-follow hook no longer exists there)

## 0.4.0

The "art + polish" release: every placeholder block and item now has real, hand-made art (some of
it animated), the Ledger Board shows the leaderboard live in-world, and a large round of tester
feedback is folded in.

### Blocks & in-world art
- Real models + textures for the **Slot Machine** (animated marquee lights), **Bounty Board**
  (two-tall notice board), **Crates** (Common/Rare/Epic arched chests whose lids swing open on a
  win), and the **Coin Flip table** (furniture-scale, with a 3D coin that pops up, tumbles, and
  lands on the result face, heads or tails)
- **Ledger Board** renders the live top-balances leaderboard directly on its face, Create
  display-board style (its own block entity + renderer; updates in real time)
- Cleaner Crate Key sprite; the NPC spawn item now uses the shopkeeper spawn egg

### Currency maker
- The custom coin name now flows into **every** message and GUI, not just the item
- On a server, the admin's coin art + name is **pushed to every player on join**: no
  hand-distributed resource pack

### NPCs & dialogue
- Any NPC can talk (Greeter role retired); role NPCs get a "Browse the shop"-style entry choice in
  their dialogue that owners can edit or remove
- Optional chat greeting → open GUI → goodbye line flow for shops
- Dialogue command actions are admin-only (hidden for non-ops, and only run when the NPC's owner is
  an operator)

### Economy
- **Villager currency trades**: villagers can rarely roll trades priced in coins instead of
  emeralds (configurable chance + rate)
- Positional **Bounty Tracker HUD** (toggle **B**), placeable via ModMenu

### UI & config
- Rebuilt the settings screen (ModMenu) with live search and inline editing
- Shop titles support `&`-color codes; the manage screen lists items as trade cards with a
  title-color swatch

### Fixes
- Hardened client-sent packet strings (length caps; URL-skins must be real web URLs)
- Removed the unused Cloth Config dependency

## 0.3.x and earlier
Currency, banking, player shops, auction house, the deep NPC system, and the full suite of economy
sinks and faucets. See the git history for details.
