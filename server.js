const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = 3000; // ALWAYS bind to 3000 for AI Studio proxy

// In-memory initial event store with rich sample data
let events = [
  {
    id: 'evt-1',
    title: "Aarav & Diya's Royal Sangeet",
    occasion: 'Wedding',
    host: 'Mr. & Mrs. Kapoor',
    date: '2026-11-18',
    time: '07:00 PM onwards',
    venue: 'The Leela Palace, Grand Ballroom, Bengaluru',
    rsvpBy: '2026-11-05',
    theme: 'Traditional Royal Splendor (Ivory & Gold)',
    wording: 'Together with their families, Mr. & Mrs. Kapoor cordially invite you to celebrate the vibrant Sangeet & Cocktail evening of Aarav & Diya. An evening of music, dancing, and heartfelt celebrations awaits!',
    cardStyle: 'royal-gold',
    guests: [
      { id: 'g1', name: 'Rajesh & Sunita Sharma', group: 'Family', salutation: 'Dear Rajesh Uncle & Sunita Aunty', personalMsg: 'Looking forward to your energetic dance performance on stage!', rsvp: 'Attending', plusOnes: 2, diet: 'Vegetarian', isVip: true },
      { id: 'g2', name: 'Ananya Verma', group: 'Friends', salutation: 'Hey Ananya!', personalMsg: 'Cannot wait to hit the dance floor with you like old times!', rsvp: 'Attending', plusOnes: 1, diet: 'Non-Vegetarian', isVip: false },
      { id: 'g3', name: 'Vikram & Priya Singhania', group: 'VIP', salutation: 'Respected Singhania Family', personalMsg: 'Your presence will add true prestige to our auspicious evening.', rsvp: 'Attending', plusOnes: 2, diet: 'Jain', isVip: true },
      { id: 'g4', name: 'Rohan Mehta', group: 'Colleagues', salutation: 'Dear Rohan', personalMsg: 'So excited to celebrate together outside office meetings!', rsvp: 'Maybe', plusOnes: 0, diet: 'Vegetarian', isVip: false },
      { id: 'g5', name: 'Kavita Pillai', group: 'Neighbors', salutation: 'Dear Kavita Ji', personalMsg: 'Please grace the occasion with the entire family.', rsvp: 'Declined', plusOnes: 0, diet: 'Vegan', isVip: false }
    ]
  },
  {
    id: 'evt-2',
    title: "Vivaan's 1st Birthday Adventure",
    occasion: 'Birthday',
    host: 'Neha & Siddharth Rao',
    date: '2026-10-24',
    time: '04:30 PM - 08:30 PM',
    venue: 'Green Meadows Clubhouse & Lawn, Pune',
    rsvpBy: '2026-10-15',
    theme: 'Safari Wild One',
    wording: 'Our little explorer Vivaan is turning ONE! Join us for an afternoon of games, sweet treats, and wild fun as we celebrate his magical first year.',
    cardStyle: 'pastel-safari',
    guests: [
      { id: 'g10', name: 'Arjun & Meera Roy', group: 'Friends', salutation: 'Hey Arjun & Meera', personalMsg: 'Bring the kids along for fun animal rides and puppet shows!', rsvp: 'Attending', plusOnes: 2, diet: 'Vegetarian', isVip: false },
      { id: 'g11', name: 'Sameer Joshi', group: 'Family', salutation: 'Dear Sameer Mamu', personalMsg: 'Vivaan is waiting for his favorite uncle!', rsvp: 'Attending', plusOnes: 1, diet: 'Vegetarian', isVip: true }
    ]
  }
];

const HTML_CONTENT = `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>InviteX - Digital Invitation Mobile App</title>
  <meta name="description" content="Production-ready digital invitation app to create, personalize, and send occasion cards, text, and animated videos with RSVP tracking.">
  <script src="https://cdn.tailwindcss.com"></script>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Cinzel:wght@500;700&family=Playfair+Display:ital,wght@0,500;0,700;1,400&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
  <script>
    tailwind.config = {
      theme: {
        extend: {
          fontFamily: {
            sans: ['"Plus Jakarta Sans"', 'sans-serif'],
            serif: ['"Playfair Display"', 'serif'],
            royal: ['"Cinzel"', 'serif'],
          },
          colors: {
            gold: {
              400: '#E6CA65',
              500: '#D4AF37',
              600: '#AA820A',
            },
            invitex: {
              primary: 'var(--brand-primary, #6366F1)',
              accent: 'var(--brand-accent, #D4AF37)',
              dark: '#0F172A',
            }
          }
        }
      }
    }
  </script>
  <style>
    :root {
      --brand-primary: #4F46E5;
      --brand-accent: #D4AF37;
    }
    body {
      font-family: 'Plus Jakarta Sans', sans-serif;
      -webkit-tap-highlight-color: transparent;
      user-select: none;
    }
    .custom-scrollbar::-webkit-scrollbar {
      width: 4px;
      height: 4px;
    }
    .custom-scrollbar::-webkit-scrollbar-thumb {
      background: #CBD5E1;
      border-radius: 4px;
    }
    .gold-shimmer {
      background: linear-gradient(135deg, #FFE082 0%, #D4AF37 50%, #B78A02 100%);
    }
    .glass-card {
      background: rgba(255, 255, 255, 0.92);
      backdrop-filter: blur(12px);
      border: 1px solid rgba(226, 232, 240, 0.8);
    }
  </style>
</head>
<body class="bg-slate-100 text-slate-800 min-h-screen flex flex-col items-center justify-start p-2 sm:p-4 md:p-6">

  <!-- Top App Bar & Environment Controls -->
  <header class="w-full max-w-4xl flex flex-wrap items-center justify-between gap-3 mb-4 px-2">
    <div class="flex items-center gap-3">
      <div id="brand-logo-icon" class="w-10 h-10 rounded-xl bg-indigo-600 text-white flex items-center justify-center font-bold text-xl shadow-md shadow-indigo-200">
        ✉️
      </div>
      <div>
        <div class="flex items-center gap-2">
          <h1 id="brand-name-display" class="font-bold text-xl tracking-tight text-slate-900">InviteX</h1>
          <span class="text-xs px-2 py-0.5 rounded-full bg-indigo-50 text-indigo-700 font-semibold border border-indigo-200">Mobile Edition</span>
        </div>
        <p id="brand-tagline-display" class="text-xs text-slate-500 font-medium">Create. Personalize. Invite.</p>
      </div>
    </div>

    <!-- Quick Toolstrip Actions -->
    <div class="flex items-center gap-2">
      <!-- Device View Toggle -->
      <button id="view-mode-btn" onclick="toggleViewMode()" class="px-3 py-1.5 rounded-lg bg-white border border-slate-200 text-xs font-semibold text-slate-700 hover:bg-slate-50 shadow-sm flex items-center gap-1.5 transition">
        <span>📱 Mobile Frame</span>
      </button>

      <!-- Download Android APK Button -->
      <a id="apk-download-btn" href="/api/download-apk" download="InviteX-v1.0-debug.apk" class="px-3.5 py-1.5 rounded-lg bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold shadow-sm flex items-center gap-1.5 transition">
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"></path></svg>
        <span>Download APK (23MB)</span>
      </a>
    </div>
  </header>

  <!-- Main App Shell Container -->
  <main id="phone-shell" class="w-full max-w-[430px] min-h-[820px] bg-white rounded-[38px] shadow-2xl border-[8px] border-slate-900 overflow-hidden flex flex-col relative transition-all duration-300">
    
    <!-- Phone Top Status Bar -->
    <div class="w-full bg-slate-900 text-white px-6 pt-2 pb-1.5 flex items-center justify-between text-[11px] font-medium tracking-wide">
      <span>09:41</span>
      <div class="w-24 h-4 bg-slate-800 rounded-full mx-auto"></div>
      <div class="flex items-center gap-1.5 text-[10px]">
        <span>5G</span>
        <span>100%</span>
      </div>
    </div>

    <!-- Phone App Header -->
    <div class="px-5 py-3 bg-white border-b border-slate-100 flex items-center justify-between sticky top-0 z-30">
      <div class="flex items-center gap-2">
        <span class="text-xl">✨</span>
        <span id="screen-title" class="font-bold text-slate-800 text-base">InviteX Home</span>
      </div>
      <div class="flex items-center gap-2">
        <button onclick="switchTab('create')" class="w-8 h-8 rounded-full bg-indigo-600 text-white flex items-center justify-center font-bold text-lg hover:bg-indigo-700 shadow-md shadow-indigo-200 transition">
          +
        </button>
      </div>
    </div>

    <!-- Screen View Container -->
    <div id="screen-container" class="flex-1 overflow-y-auto custom-scrollbar p-4 bg-slate-50">
      
      <!-- ==================== TAB 1: HOME SCREEN ==================== -->
      <section id="tab-home" class="space-y-4">
        <!-- Hero Banner with CTA -->
        <div class="relative overflow-hidden rounded-2xl bg-gradient-to-br from-indigo-900 via-indigo-800 to-slate-900 text-white p-5 shadow-lg">
          <div class="absolute -right-4 -bottom-6 opacity-20 text-7xl font-serif">✉️</div>
          <div class="relative z-10 space-y-2">
            <span class="inline-block px-2.5 py-0.5 rounded-full bg-indigo-500/30 text-indigo-200 text-[11px] font-semibold border border-indigo-400/30">
              Personalized for every guest
            </span>
            <h2 class="text-lg font-bold leading-tight">Craft Distinctive Digital Invitations in Minutes</h2>
            <p class="text-xs text-indigo-200 leading-relaxed">Cards, WhatsApp Rich Text & 4K AI Animated Videos.</p>
            <button onclick="startNewWizard()" class="mt-2 w-full py-2.5 rounded-xl bg-gradient-to-r from-amber-400 to-amber-500 hover:from-amber-300 hover:to-amber-400 text-slate-950 font-bold text-xs shadow-md transition flex items-center justify-center gap-1.5">
              <span>+ Create New Invitation</span>
            </button>
          </div>
        </div>

        <!-- 4K AI Video Spotlight -->
        <div onclick="switchTab('video')" class="cursor-pointer rounded-2xl bg-gradient-to-r from-purple-900 to-indigo-900 text-white p-4 shadow-md flex items-center justify-between border border-purple-500/30 hover:scale-[1.01] transition">
          <div class="space-y-1">
            <span class="text-[10px] font-bold px-2 py-0.5 rounded bg-purple-500/40 text-purple-200 uppercase tracking-wider">New 4K Studio</span>
            <h3 class="text-sm font-bold">AI Video Invitation Studio</h3>
            <p class="text-[11px] text-purple-200">Cinematic text reveal, music & 4K export</p>
          </div>
          <div class="w-10 h-10 rounded-full bg-purple-500/30 flex items-center justify-center text-lg">
            🎬
          </div>
        </div>

        <!-- Active Events & Live RSVPs -->
        <div class="space-y-2">
          <div class="flex items-center justify-between">
            <h3 class="font-bold text-xs text-slate-900 uppercase tracking-wider">Active Events & RSVP</h3>
            <button onclick="switchTab('events')" class="text-xs font-semibold text-indigo-600 hover:text-indigo-800">View All</button>
          </div>
          
          <div id="home-events-list" class="space-y-2.5">
            <!-- Rendered dynamically -->
          </div>
        </div>

        <!-- Popular Occasions Quick Grid -->
        <div class="space-y-2">
          <h3 class="font-bold text-xs text-slate-900 uppercase tracking-wider">Popular Occasions</h3>
          <div class="grid grid-cols-4 gap-2 text-center text-xs">
            <div onclick="startWizardWithOccasion('Wedding')" class="p-2.5 bg-white rounded-xl border border-slate-200/80 shadow-sm cursor-pointer hover:border-indigo-500 transition">
              <div class="text-2xl mb-1">💍</div>
              <span class="font-medium text-[11px] text-slate-700">Wedding</span>
            </div>
            <div onclick="startWizardWithOccasion('Birthday')" class="p-2.5 bg-white rounded-xl border border-slate-200/80 shadow-sm cursor-pointer hover:border-indigo-500 transition">
              <div class="text-2xl mb-1">🎂</div>
              <span class="font-medium text-[11px] text-slate-700">Birthday</span>
            </div>
            <div onclick="startWizardWithOccasion('Religious')" class="p-2.5 bg-white rounded-xl border border-slate-200/80 shadow-sm cursor-pointer hover:border-indigo-500 transition">
              <div class="text-2xl mb-1">🪔</div>
              <span class="font-medium text-[11px] text-slate-700">Pooja</span>
            </div>
            <div onclick="startWizardWithOccasion('Party')" class="p-2.5 bg-white rounded-xl border border-slate-200/80 shadow-sm cursor-pointer hover:border-indigo-500 transition">
              <div class="text-2xl mb-1">🥂</div>
              <span class="font-medium text-[11px] text-slate-700">Party</span>
            </div>
          </div>
        </div>

        <!-- Featured Templates Teaser -->
        <div class="space-y-2">
          <div class="flex items-center justify-between">
            <h3 class="font-bold text-xs text-slate-900 uppercase tracking-wider">Curated Luxury Templates</h3>
            <button onclick="switchTab('templates')" class="text-xs font-semibold text-indigo-600 hover:text-indigo-800">Browse</button>
          </div>
          <div class="grid grid-cols-2 gap-2.5">
            <div onclick="useTemplate('royal-gold')" class="p-3 rounded-xl bg-gradient-to-br from-amber-950 to-slate-900 text-amber-100 border border-amber-500/40 cursor-pointer shadow-sm">
              <span class="text-[10px] font-semibold text-amber-400">Indian Royal</span>
              <h4 class="font-serif font-bold text-sm text-amber-200">Kundan Mandala</h4>
              <p class="text-[10px] text-amber-300/80 mt-1">Rich burgundy & gold foil borders</p>
            </div>
            <div onclick="useTemplate('minimal-slate')" class="p-3 rounded-xl bg-gradient-to-br from-slate-900 to-slate-800 text-slate-100 border border-slate-700 cursor-pointer shadow-sm">
              <span class="text-[10px] font-semibold text-indigo-300">Modern Luxe</span>
              <h4 class="font-sans font-bold text-sm text-white">Minimalist Onyx</h4>
              <p class="text-[10px] text-slate-400 mt-1">Clean serif typography & foil line</p>
            </div>
          </div>
        </div>
      </section>

      <!-- ==================== TAB 2: CREATE WIZARD ==================== -->
      <section id="tab-create" class="hidden space-y-4">
        <!-- Step Progress Tracker -->
        <div class="bg-white p-3 rounded-2xl border border-slate-200 shadow-sm">
          <div class="flex items-center justify-between text-[11px] font-semibold text-slate-600 mb-1.5">
            <span id="wizard-step-label">Step 1 of 7: Occasion</span>
            <span id="wizard-step-percent" class="text-indigo-600 font-bold">14%</span>
          </div>
          <div class="w-full h-1.5 bg-slate-100 rounded-full overflow-hidden">
            <div id="wizard-progress-bar" class="h-full bg-indigo-600 rounded-full transition-all duration-300" style="width: 14%"></div>
          </div>
        </div>

        <!-- Wizard Step 1: Occasion Selector -->
        <div id="wizard-step-1" class="space-y-3">
          <div class="space-y-1">
            <h3 class="font-bold text-slate-900 text-base">What are you celebrating?</h3>
            <p class="text-xs text-slate-500">Pick an occasion to customize layout, wording, and motifs.</p>
          </div>
          <div class="grid grid-cols-2 gap-2.5">
            <button onclick="selectOccasion('Wedding')" class="occasion-card p-3 rounded-xl border-2 border-indigo-600 bg-indigo-50/50 text-left transition flex items-center gap-3">
              <span class="text-2xl">💍</span>
              <div>
                <div class="font-bold text-xs text-slate-900">Wedding / Shaadi</div>
                <div class="text-[10px] text-slate-500">Sangeet, Reception, Roka</div>
              </div>
            </button>
            <button onclick="selectOccasion('Birthday')" class="occasion-card p-3 rounded-xl border border-slate-200 bg-white text-left transition flex items-center gap-3 hover:border-slate-300">
              <span class="text-2xl">🎂</span>
              <div>
                <div class="font-bold text-xs text-slate-900">Birthday</div>
                <div class="text-[10px] text-slate-500">Kids, Milestones, Sweet 16</div>
              </div>
            </button>
            <button onclick="selectOccasion('Anniversary')" class="occasion-card p-3 rounded-xl border border-slate-200 bg-white text-left transition flex items-center gap-3 hover:border-slate-300">
              <span class="text-2xl">🥂</span>
              <div>
                <div class="font-bold text-xs text-slate-900">Anniversary</div>
                <div class="text-[10px] text-slate-500">Silver, Golden, Jubilee</div>
              </div>
            </button>
            <button onclick="selectOccasion('Baby Shower')" class="occasion-card p-3 rounded-xl border border-slate-200 bg-white text-left transition flex items-center gap-3 hover:border-slate-300">
              <span class="text-2xl">🍼</span>
              <div>
                <div class="font-bold text-xs text-slate-900">Baby Shower</div>
                <div class="text-[10px] text-slate-500">Godh Bharai, Welcome</div>
              </div>
            </button>
            <button onclick="selectOccasion('Housewarming')" class="occasion-card p-3 rounded-xl border border-slate-200 bg-white text-left transition flex items-center gap-3 hover:border-slate-300">
              <span class="text-2xl">🏡</span>
              <div>
                <div class="font-bold text-xs text-slate-900">Housewarming</div>
                <div class="text-[10px] text-slate-500">Griha Pravesh</div>
              </div>
            </button>
            <button onclick="selectOccasion('Religious')" class="occasion-card p-3 rounded-xl border border-slate-200 bg-white text-left transition flex items-center gap-3 hover:border-slate-300">
              <span class="text-2xl">🪔</span>
              <div>
                <div class="font-bold text-xs text-slate-900">Pooja / Religious</div>
                <div class="text-[10px] text-slate-500">Mata Ki Chowki, Havan</div>
              </div>
            </button>
            <button onclick="selectOccasion('Festival')" class="occasion-card p-3 rounded-xl border border-slate-200 bg-white text-left transition flex items-center gap-3 hover:border-slate-300">
              <span class="text-2xl">✨</span>
              <div>
                <div class="font-bold text-xs text-slate-900">Festival Party</div>
                <div class="text-[10px] text-slate-500">Diwali, Eid, Christmas</div>
              </div>
            </button>
            <button onclick="selectOccasion('Business')" class="occasion-card p-3 rounded-xl border border-slate-200 bg-white text-left transition flex items-center gap-3 hover:border-slate-300">
              <span class="text-2xl">💼</span>
              <div>
                <div class="font-bold text-xs text-slate-900">Gala / Summit</div>
                <div class="text-[10px] text-slate-500">Product Launch, Dinner</div>
              </div>
            </button>
          </div>
        </div>

        <!-- Wizard Step 2: Questionnaire -->
        <div id="wizard-step-2" class="hidden space-y-3">
          <div class="space-y-1">
            <h3 class="font-bold text-slate-900 text-base">Event Details</h3>
            <p class="text-xs text-slate-500">Provide key event specifics for the AI wording generator.</p>
          </div>
          <div class="space-y-2.5 text-xs">
            <div>
              <label class="block font-semibold text-slate-700 mb-1">Host Name(s)</label>
              <input id="input-host" type="text" value="Mr. & Mrs. Kapoor" class="w-full px-3 py-2 rounded-xl border border-slate-200 focus:border-indigo-600 outline-none">
            </div>
            <div>
              <label class="block font-semibold text-slate-700 mb-1">Event Title / Honoree</label>
              <input id="input-title" type="text" value="Aarav & Diya's Sangeet Ceremony" class="w-full px-3 py-2 rounded-xl border border-slate-200 focus:border-indigo-600 outline-none">
            </div>
            <div class="grid grid-cols-2 gap-2">
              <div>
                <label class="block font-semibold text-slate-700 mb-1">Date</label>
                <input id="input-date" type="date" value="2026-11-18" class="w-full px-3 py-2 rounded-xl border border-slate-200 focus:border-indigo-600 outline-none">
              </div>
              <div>
                <label class="block font-semibold text-slate-700 mb-1">Time</label>
                <input id="input-time" type="text" value="07:00 PM onwards" class="w-full px-3 py-2 rounded-xl border border-slate-200 focus:border-indigo-600 outline-none">
              </div>
            </div>
            <div>
              <label class="block font-semibold text-slate-700 mb-1">Venue & City</label>
              <input id="input-venue" type="text" value="The Leela Palace, Grand Ballroom, Bengaluru" class="w-full px-3 py-2 rounded-xl border border-slate-200 focus:border-indigo-600 outline-none">
            </div>
            <div class="grid grid-cols-2 gap-2">
              <div>
                <label class="block font-semibold text-slate-700 mb-1">RSVP Deadline</label>
                <input id="input-rsvp-by" type="date" value="2026-11-05" class="w-full px-3 py-2 rounded-xl border border-slate-200 focus:border-indigo-600 outline-none">
              </div>
              <div>
                <label class="block font-semibold text-slate-700 mb-1">Dress Code / Theme</label>
                <input id="input-theme" type="text" value="Traditional Ivory & Gold" class="w-full px-3 py-2 rounded-xl border border-slate-200 focus:border-indigo-600 outline-none">
              </div>
            </div>
          </div>
        </div>

        <!-- Wizard Step 3: AI Wording Studio -->
        <div id="wizard-step-3" class="hidden space-y-3">
          <div class="space-y-1">
            <div class="flex items-center gap-1.5">
              <span class="text-sm">✨</span>
              <h3 class="font-bold text-slate-900 text-base">AI Wording Studio</h3>
            </div>
            <p class="text-xs text-slate-500">Pick an invitation tone, transform with one tap, or craft custom lines.</p>
          </div>

          <!-- Tone Chips -->
          <div class="space-y-1.5">
            <span class="text-[11px] font-semibold text-slate-600 uppercase tracking-wider">Select Tone</span>
            <div class="flex flex-wrap gap-1.5 text-xs">
              <button onclick="setAiTone('Warm')" class="tone-btn px-2.5 py-1 rounded-lg bg-indigo-600 text-white font-medium">Warm</button>
              <button onclick="setAiTone('Formal')" class="tone-btn px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-slate-700 font-medium">Formal</button>
              <button onclick="setAiTone('Royal')" class="tone-btn px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-slate-700 font-medium">Royal</button>
              <button onclick="setAiTone('Casual')" class="tone-btn px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-slate-700 font-medium">Casual</button>
              <button onclick="setAiTone('Poetic')" class="tone-btn px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-slate-700 font-medium">Poetic</button>
              <button onclick="setAiTone('Humorous')" class="tone-btn px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-slate-700 font-medium">Humorous</button>
            </div>
          </div>

          <!-- 1-Tap Transforms -->
          <div class="space-y-1.5">
            <span class="text-[11px] font-semibold text-slate-600 uppercase tracking-wider">1-Tap Transforms</span>
            <div class="flex flex-wrap gap-1.5 text-[11px]">
              <button onclick="applyTransform('shorter')" class="px-2.5 py-1 rounded-md bg-slate-100 hover:bg-slate-200 text-slate-700 font-medium">✂️ Shorter</button>
              <button onclick="applyTransform('rhyme')" class="px-2.5 py-1 rounded-md bg-slate-100 hover:bg-slate-200 text-slate-700 font-medium">🎶 Rhyme</button>
              <button onclick="applyTransform('hindi')" class="px-2.5 py-1 rounded-md bg-amber-50 hover:bg-amber-100 text-amber-800 font-medium border border-amber-200">🇮🇳 Hindi Wording</button>
              <button onclick="applyTransform('spanish')" class="px-2.5 py-1 rounded-md bg-slate-100 hover:bg-slate-200 text-slate-700 font-medium">🇪🇸 Spanish</button>
            </div>
          </div>

          <!-- Editable Wording Box -->
          <div class="space-y-1">
            <label class="block font-semibold text-slate-700 text-xs">Generated Invitation Text</label>
            <textarea id="ai-wording-output" rows="4" class="w-full p-3 text-xs leading-relaxed rounded-xl border border-slate-200 focus:border-indigo-600 outline-none font-sans bg-white shadow-inner"></textarea>
          </div>
        </div>

        <!-- Wizard Step 4: Luxury Card Designer -->
        <div id="wizard-step-4" class="hidden space-y-3">
          <div class="space-y-1">
            <h3 class="font-bold text-slate-900 text-base">Luxury Card Designer</h3>
            <p class="text-xs text-slate-500">Live preview rendered on SVG canvas with customizable foil & motifs.</p>
          </div>

          <!-- Live Card Canvas -->
          <div id="card-preview-wrapper" class="relative rounded-2xl p-5 shadow-xl border-2 border-amber-400/80 transition-all bg-gradient-to-b from-[#2B0914] via-[#1A050B] to-[#0D0205] text-amber-100 text-center flex flex-col items-center justify-between min-h-[340px]">
            <!-- Decorative Border Frame -->
            <div class="absolute inset-2 border border-amber-400/40 rounded-xl pointer-events-none"></div>
            <div class="absolute inset-3 border border-amber-400/20 rounded-lg pointer-events-none"></div>
            
            <div class="z-10 space-y-2 w-full pt-2">
              <div id="card-motif-icon" class="text-3xl text-amber-300">🪔</div>
              <p id="card-host-text" class="text-[11px] font-medium tracking-widest text-amber-300 uppercase">Mr. & Mrs. Kapoor</p>
              <p class="text-[10px] text-amber-200/70 italic">Cordially invite you to the auspicious celebration of</p>
              <h2 id="card-title-text" class="font-royal text-base md:text-lg font-bold text-amber-100 tracking-wide">Aarav & Diya's Sangeet</h2>
            </div>

            <div class="z-10 my-2 px-3">
              <p id="card-body-text" class="text-[11px] leading-relaxed text-amber-200/90 font-serif italic">
                An evening of celebratory music, vibrant dancing, and cherished memories.
              </p>
            </div>

            <div class="z-10 space-y-1 w-full pb-2 border-t border-amber-400/30 pt-2 text-[10px] text-amber-200">
              <div id="card-date-time-text" class="font-semibold text-amber-300">Wednesday, 18 Nov 2026 • 07:00 PM</div>
              <div id="card-venue-text" class="text-amber-200/80 truncate px-2">The Leela Palace, Grand Ballroom</div>
              <div id="card-rsvp-deadline" class="text-[9px] text-amber-400/80">RSVP by 5 Nov 2026</div>
            </div>
          </div>

          <!-- Card Style Switcher -->
          <div class="space-y-1.5">
            <span class="text-[11px] font-semibold text-slate-600 uppercase tracking-wider">Card Theme Style</span>
            <div class="grid grid-cols-3 gap-2 text-xs">
              <button onclick="setCardTheme('royal-burgundy')" class="p-2 rounded-lg bg-amber-950 text-amber-200 border border-amber-500 font-semibold text-center">Royal Gold</button>
              <button onclick="setCardTheme('minimal-slate')" class="p-2 rounded-lg bg-slate-900 text-white border border-slate-700 font-semibold text-center">Onyx Slate</button>
              <button onclick="setCardTheme('emerald-luxe')" class="p-2 rounded-lg bg-emerald-950 text-emerald-200 border border-emerald-500 font-semibold text-center">Emerald Luxe</button>
            </div>
          </div>
        </div>

        <!-- Wizard Step 5: Contact Selection -->
        <div id="wizard-step-5" class="hidden space-y-3">
          <div class="space-y-1">
            <h3 class="font-bold text-slate-900 text-base">Select Guests & Contacts</h3>
            <p class="text-xs text-slate-500">Pick from contacts or add new guests. Personalize them next.</p>
          </div>

          <!-- Group Filter Tabs -->
          <div class="flex gap-1.5 overflow-x-auto custom-scrollbar pb-1 text-xs">
            <button onclick="filterGuests('All')" class="guest-filter-btn px-3 py-1 rounded-full bg-indigo-600 text-white font-medium whitespace-nowrap">All (5)</button>
            <button onclick="filterGuests('Family')" class="guest-filter-btn px-3 py-1 rounded-full bg-white border border-slate-200 text-slate-700 font-medium whitespace-nowrap">Family</button>
            <button onclick="filterGuests('VIP')" class="guest-filter-btn px-3 py-1 rounded-full bg-white border border-slate-200 text-slate-700 font-medium whitespace-nowrap">VIPs</button>
            <button onclick="filterGuests('Friends')" class="guest-filter-btn px-3 py-1 rounded-full bg-white border border-slate-200 text-slate-700 font-medium whitespace-nowrap">Friends</button>
          </div>

          <!-- Contact List Checkboxes -->
          <div id="wizard-contacts-list" class="space-y-2 max-h-[300px] overflow-y-auto custom-scrollbar">
            <!-- Populated via JavaScript -->
          </div>
        </div>

        <!-- Wizard Step 6: Individual Personalization Engine -->
        <div id="wizard-step-6" class="hidden space-y-3">
          <div class="space-y-1">
            <div class="flex items-center gap-1.5">
              <span class="text-sm">🎯</span>
              <h3 class="font-bold text-slate-900 text-base">Guest Personalization</h3>
            </div>
            <p class="text-xs text-slate-500">Every guest receives an invitation addressed uniquely to them.</p>
          </div>

          <!-- Guest Switcher Carousel -->
          <div id="personalize-guest-selector" class="flex gap-2 overflow-x-auto custom-scrollbar pb-2">
            <!-- Rendered via JS -->
          </div>

          <!-- Active Guest Customizer Form -->
          <div id="active-guest-editor" class="bg-white p-4 rounded-2xl border border-indigo-200 shadow-sm space-y-3 text-xs">
            <!-- Dynamic Editor Content -->
          </div>
        </div>

        <!-- Wizard Step 7: Format & Official Share -->
        <div id="wizard-step-7" class="hidden space-y-3">
          <div class="space-y-1">
            <h3 class="font-bold text-slate-900 text-base">Choose Format & Share</h3>
            <p class="text-xs text-slate-500">Share individually or dispatch via official WhatsApp / SMS.</p>
          </div>

          <!-- Delivery Format Tabs -->
          <div class="grid grid-cols-3 gap-2 text-center text-xs">
            <button onclick="selectFormat('card')" id="fmt-card-btn" class="p-2.5 rounded-xl border-2 border-indigo-600 bg-indigo-50 font-bold text-indigo-900">
              <div class="text-xl mb-0.5">🖼️</div>
              Digital Card
            </button>
            <button onclick="selectFormat('text')" id="fmt-text-btn" class="p-2.5 rounded-xl border border-slate-200 bg-white font-medium text-slate-700">
              <div class="text-xl mb-0.5">💬</div>
              Rich Text
            </button>
            <button onclick="selectFormat('video')" id="fmt-video-btn" class="p-2.5 rounded-xl border border-slate-200 bg-white font-medium text-slate-700">
              <div class="text-xl mb-0.5">🎬</div>
              4K Video
            </button>
          </div>

          <!-- Generated Guest Preview -->
          <div class="bg-slate-900 text-white p-4 rounded-2xl space-y-2 text-xs">
            <div class="flex items-center justify-between text-[11px] text-slate-400">
              <span>Personalized WhatsApp Message</span>
              <span class="text-emerald-400">✓ Ready to Send</span>
            </div>
            <p id="share-preview-text" class="text-slate-200 leading-relaxed font-sans whitespace-pre-line"></p>
          </div>

          <!-- Direct Sharing Actions -->
          <div class="space-y-2">
            <button onclick="shareWhatsApp()" class="w-full py-3 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-xs shadow-md transition flex items-center justify-center gap-2">
              <span>💬 Send via WhatsApp (Personalized)</span>
            </button>
            <div class="grid grid-cols-2 gap-2">
              <button onclick="copyShareLink()" class="py-2.5 rounded-xl bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 font-semibold text-xs shadow-sm flex items-center justify-center gap-1.5">
                <span>🔗 Copy RSVP Link</span>
              </button>
              <button onclick="showQrModal()" class="py-2.5 rounded-xl bg-white border border-slate-200 hover:bg-slate-50 text-slate-700 font-semibold text-xs shadow-sm flex items-center justify-center gap-1.5">
                <span>📱 Scan QR Code</span>
              </button>
            </div>
          </div>
        </div>

        <!-- Wizard Navigation Bottom Bar -->
        <div class="flex items-center justify-between pt-2 border-t border-slate-200">
          <button id="wizard-prev-btn" onclick="wizardPrev()" class="px-4 py-2 rounded-xl bg-white border border-slate-200 text-xs font-semibold text-slate-700 hover:bg-slate-50 disabled:opacity-40 transition">
            Back
          </button>
          <button id="wizard-next-btn" onclick="wizardNext()" class="px-6 py-2 rounded-xl bg-indigo-600 text-white text-xs font-bold hover:bg-indigo-700 shadow-md shadow-indigo-200 transition">
            Continue →
          </button>
        </div>
      </section>

      <!-- ==================== TAB 3: EVENTS & RSVP TRACKER ==================== -->
      <section id="tab-events" class="hidden space-y-4">
        <!-- Event Switcher Dropdown -->
        <div class="bg-white p-3 rounded-2xl border border-slate-200 shadow-sm flex items-center justify-between">
          <div>
            <label class="block text-[10px] font-bold text-slate-400 uppercase">Selected Event</label>
            <select id="events-dropdown" onchange="changeActiveEvent(this.value)" class="font-bold text-xs text-slate-800 bg-transparent outline-none cursor-pointer">
              <!-- Rendered dynamically -->
            </select>
          </div>
          <button onclick="switchTab('create')" class="text-xs font-bold text-indigo-600 hover:text-indigo-800">+ New</button>
        </div>

        <!-- RSVP KPI Counters -->
        <div class="grid grid-cols-4 gap-2 text-center">
          <div class="p-2.5 bg-white rounded-xl border border-slate-200 shadow-sm">
            <span id="kpi-total" class="block font-bold text-base text-slate-900">5</span>
            <span class="text-[10px] text-slate-500">Invited</span>
          </div>
          <div class="p-2.5 bg-emerald-50 rounded-xl border border-emerald-200 shadow-sm">
            <span id="kpi-attending" class="block font-bold text-base text-emerald-700">3</span>
            <span class="text-[10px] text-emerald-600">Attending</span>
          </div>
          <div class="p-2.5 bg-amber-50 rounded-xl border border-amber-200 shadow-sm">
            <span id="kpi-maybe" class="block font-bold text-base text-amber-700">1</span>
            <span class="text-[10px] text-amber-600">Pending</span>
          </div>
          <div class="p-2.5 bg-rose-50 rounded-xl border border-rose-200 shadow-sm">
            <span id="kpi-declined" class="block font-bold text-base text-rose-700">1</span>
            <span class="text-[10px] text-rose-600">Declined</span>
          </div>
        </div>

        <!-- Catering & Dietary Analytics -->
        <div class="bg-white p-3.5 rounded-2xl border border-slate-200 shadow-sm space-y-2.5">
          <div class="flex items-center justify-between">
            <h4 class="font-bold text-xs text-slate-900">Catering & Dietary Breakdown</h4>
            <span class="text-[10px] px-2 py-0.5 rounded-full bg-slate-100 text-slate-600 font-semibold">Live Counts</span>
          </div>
          <div class="space-y-2 text-xs">
            <div>
              <div class="flex justify-between text-[11px] mb-0.5">
                <span class="text-slate-600">Vegetarian</span>
                <span id="diet-veg-count" class="font-bold text-slate-800">2 meals</span>
              </div>
              <div class="w-full h-1.5 bg-slate-100 rounded-full overflow-hidden">
                <div id="diet-veg-bar" class="h-full bg-emerald-500 rounded-full" style="width: 50%"></div>
              </div>
            </div>
            <div>
              <div class="flex justify-between text-[11px] mb-0.5">
                <span class="text-slate-600">Non-Vegetarian</span>
                <span id="diet-nonveg-count" class="font-bold text-slate-800">1 meal</span>
              </div>
              <div class="w-full h-1.5 bg-slate-100 rounded-full overflow-hidden">
                <div id="diet-nonveg-bar" class="h-full bg-rose-500 rounded-full" style="width: 25%"></div>
              </div>
            </div>
            <div>
              <div class="flex justify-between text-[11px] mb-0.5">
                <span class="text-slate-600">Jain (No Onion/Garlic)</span>
                <span id="diet-jain-count" class="font-bold text-slate-800">1 meal</span>
              </div>
              <div class="w-full h-1.5 bg-slate-100 rounded-full overflow-hidden">
                <div id="diet-jain-bar" class="h-full bg-amber-500 rounded-full" style="width: 25%"></div>
              </div>
            </div>
          </div>
        </div>

        <!-- Guest Responses List -->
        <div class="space-y-2">
          <div class="flex items-center justify-between">
            <h4 class="font-bold text-xs text-slate-900">Guest Responses</h4>
            <button onclick="simulateNewRsvp()" class="px-2.5 py-1 rounded-lg bg-indigo-50 text-indigo-700 hover:bg-indigo-100 font-semibold text-[11px] transition">
              + Simulate Guest RSVP
            </button>
          </div>
          <div id="events-guests-list" class="space-y-2">
            <!-- Rendered dynamically -->
          </div>
        </div>
      </section>

      <!-- ==================== TAB 4: TEMPLATES LIBRARY ==================== -->
      <section id="tab-templates" class="hidden space-y-4">
        <div class="space-y-1">
          <h3 class="font-bold text-slate-900 text-base">Curated Template Gallery</h3>
          <p class="text-xs text-slate-500">Pick any design to pre-fill the creation wizard.</p>
        </div>

        <div class="grid grid-cols-1 gap-3">
          <!-- Template Card 1 -->
          <div class="p-4 rounded-2xl bg-gradient-to-br from-[#2B0914] to-[#120207] text-amber-100 border border-amber-500/40 shadow-md space-y-2">
            <div class="flex justify-between items-start">
              <span class="text-[10px] font-bold px-2 py-0.5 rounded bg-amber-500/20 text-amber-300">WEDDING & RECEPTION</span>
              <span class="text-amber-400 font-serif">★★★★★</span>
            </div>
            <h4 class="font-royal font-bold text-base text-amber-200">Royal Rajasthani Kundan</h4>
            <p class="text-xs text-amber-200/70">Rich crimson velvet texture with intricate golden mandalas and ornate Sanskrit Shloka headers.</p>
            <button onclick="useTemplate('royal-burgundy')" class="w-full py-2 rounded-xl bg-amber-500 hover:bg-amber-400 text-slate-950 font-bold text-xs transition">
              Use This Template
            </button>
          </div>

          <!-- Template Card 2 -->
          <div class="p-4 rounded-2xl bg-gradient-to-br from-slate-950 to-slate-900 text-white border border-slate-700 shadow-md space-y-2">
            <div class="flex justify-between items-start">
              <span class="text-[10px] font-bold px-2 py-0.5 rounded bg-indigo-500/20 text-indigo-300">MODERN COCKTAIL</span>
              <span class="text-indigo-300 font-serif">★★★★★</span>
            </div>
            <h4 class="font-sans font-bold text-base text-white">Midnight Onyx & Platinum</h4>
            <p class="text-xs text-slate-400">Understated minimalist layout with refined serif typography and fine hairline dividers.</p>
            <button onclick="useTemplate('minimal-slate')" class="w-full py-2 rounded-xl bg-white hover:bg-slate-100 text-slate-900 font-bold text-xs transition">
              Use This Template
            </button>
          </div>

          <!-- Template Card 3 -->
          <div class="p-4 rounded-2xl bg-gradient-to-br from-emerald-950 to-slate-950 text-emerald-100 border border-emerald-500/40 shadow-md space-y-2">
            <div class="flex justify-between items-start">
              <span class="text-[10px] font-bold px-2 py-0.5 rounded bg-emerald-500/20 text-emerald-300">TRADITIONAL POOJA</span>
              <span class="text-emerald-300 font-serif">★★★★★</span>
            </div>
            <h4 class="font-serif font-bold text-base text-emerald-200">Temple Marigold & Emerald</h4>
            <p class="text-xs text-emerald-200/70">Auspicious floral garlands and golden Diya lamps for Griha Pravesh and religious rituals.</p>
            <button onclick="useTemplate('emerald-luxe')" class="w-full py-2 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-xs transition">
              Use This Template
            </button>
          </div>
        </div>
      </section>

      <!-- ==================== TAB 5: 4K AI VIDEO STUDIO ==================== -->
      <section id="tab-video" class="hidden space-y-4">
        <div class="space-y-1">
          <div class="flex items-center gap-1.5">
            <span class="text-base">🎬</span>
            <h3 class="font-bold text-slate-900 text-base">4K AI Video Invitation Studio</h3>
          </div>
          <p class="text-xs text-slate-500">Transform static cards into high-definition animated video invites.</p>
        </div>

        <!-- Simulated Video Player Canvas -->
        <div id="video-stage" class="relative rounded-2xl bg-slate-950 text-white aspect-[9/14] flex flex-col items-center justify-between p-6 shadow-2xl border border-slate-800 overflow-hidden">
          <!-- Animated Background Glow -->
          <div class="absolute inset-0 bg-[radial-gradient(circle_at_center,_var(--tw-gradient-stops))] from-indigo-900/40 via-purple-950/20 to-slate-950"></div>
          
          <div class="relative z-10 w-full flex justify-between items-center text-[10px] text-slate-400">
            <span class="px-2 py-0.5 rounded bg-red-600 text-white font-bold">4K 60FPS</span>
            <span id="video-timer">00:04 / 00:15</span>
          </div>

          <!-- Center Dynamic Slide Frame -->
          <div id="video-slide-content" class="relative z-10 text-center space-y-3 transition-all duration-500 scale-100">
            <div class="text-4xl animate-bounce">💍</div>
            <p class="text-[11px] uppercase tracking-widest text-amber-300 font-serif">Together With Families</p>
            <h2 class="font-royal text-xl font-bold text-amber-100">Aarav & Diya</h2>
            <p class="text-xs text-slate-300 italic font-serif">Invite you to celebrate their Sangeet Night</p>
          </div>

          <!-- Video Controls -->
          <div class="relative z-10 w-full space-y-3">
            <div class="w-full bg-slate-800 h-1.5 rounded-full overflow-hidden">
              <div id="video-progress" class="bg-amber-400 h-full rounded-full transition-all duration-300" style="width: 28%"></div>
            </div>
            <div class="flex items-center justify-center gap-4">
              <button onclick="restartVideo()" class="text-lg text-slate-400 hover:text-white">⏮</button>
              <button id="video-play-btn" onclick="toggleVideoPlay()" class="w-12 h-12 rounded-full bg-amber-400 text-slate-950 font-bold flex items-center justify-center text-lg hover:scale-105 shadow-lg shadow-amber-400/30 transition">
                ▶
              </button>
              <button onclick="toggleAudioTrack()" id="audio-toggle-btn" class="text-lg text-slate-400 hover:text-white">🔊</button>
            </div>
          </div>
        </div>

        <!-- Render Controls -->
        <div class="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm space-y-2.5">
          <div class="flex items-center justify-between text-xs">
            <span class="font-semibold text-slate-700">Audio Soundtrack:</span>
            <span id="current-track-name" class="font-bold text-indigo-600">Royal Shehnai & Ambient Strings</span>
          </div>
          <button onclick="simulateExportVideo()" class="w-full py-2.5 rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white font-bold text-xs shadow-md transition flex items-center justify-center gap-1.5">
            <span>Render & Export 4K MP4 Video</span>
          </button>
        </div>
      </section>

      <!-- ==================== TAB 6: PROFILE & BRANDING ==================== -->
      <section id="tab-profile" class="hidden space-y-4">
        <!-- Host Profile Card -->
        <div class="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm flex items-center gap-3">
          <div class="w-12 h-12 rounded-full bg-gradient-to-tr from-indigo-600 to-purple-600 text-white flex items-center justify-center text-xl font-bold">
            VK
          </div>
          <div class="flex-1">
            <h3 class="font-bold text-sm text-slate-900">Vikram Kapoor</h3>
            <p class="text-xs text-slate-500">kapoor.family@gmail.com</p>
            <span class="inline-block mt-1 text-[10px] font-semibold px-2 py-0.5 rounded-full bg-emerald-50 text-emerald-700 border border-emerald-200">InviteX Pro Member</span>
          </div>
        </div>

        <!-- Easy Brand Customization (Requested by User) -->
        <div class="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm space-y-3">
          <div class="space-y-1">
            <h4 class="font-bold text-xs text-slate-900 uppercase tracking-wider">White-Label & Branding Controls</h4>
            <p class="text-xs text-slate-500">Customize the app name, logo, and theme color on the fly.</p>
          </div>
          
          <div class="space-y-2.5 text-xs">
            <div>
              <label class="block font-semibold text-slate-700 mb-1">App Name</label>
              <input id="brand-name-input" type="text" value="InviteX" oninput="updateBrandName(this.value)" class="w-full px-3 py-2 rounded-xl border border-slate-200 focus:border-indigo-600 outline-none font-semibold">
            </div>
            <div>
              <label class="block font-semibold text-slate-700 mb-1">Brand Tagline</label>
              <input id="brand-tagline-input" type="text" value="Create. Personalize. Invite." oninput="updateBrandTagline(this.value)" class="w-full px-3 py-2 rounded-xl border border-slate-200 focus:border-indigo-600 outline-none">
            </div>
            <div>
              <label class="block font-semibold text-slate-700 mb-1">Theme Accent Color</label>
              <div class="flex gap-2">
                <button onclick="setBrandThemeColor('#4F46E5', 'Indigo')" class="w-7 h-7 rounded-full bg-indigo-600 border-2 border-white shadow-sm ring-2 ring-indigo-600"></button>
                <button onclick="setBrandThemeColor('#059669', 'Emerald')" class="w-7 h-7 rounded-full bg-emerald-600 border-2 border-white shadow-sm"></button>
                <button onclick="setBrandThemeColor('#D97706', 'Gold')" class="w-7 h-7 rounded-full bg-amber-600 border-2 border-white shadow-sm"></button>
                <button onclick="setBrandThemeColor('#E11D48', 'Rose')" class="w-7 h-7 rounded-full bg-rose-600 border-2 border-white shadow-sm"></button>
                <button onclick="setBrandThemeColor('#0F172A', 'Slate')" class="w-7 h-7 rounded-full bg-slate-900 border-2 border-white shadow-sm"></button>
              </div>
            </div>
          </div>
        </div>

        <!-- Multi-Language Localization -->
        <div class="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm space-y-2">
          <h4 class="font-bold text-xs text-slate-900 uppercase tracking-wider">Language & Localization</h4>
          <select id="app-language-select" class="w-full px-3 py-2 rounded-xl border border-slate-200 text-xs font-medium outline-none">
            <option value="en">English (Default)</option>
            <option value="hi">हिंदी (Hindi)</option>
            <option value="es">Español (Spanish)</option>
            <option value="fr">Français (French)</option>
            <option value="gu">ગુજરાતી (Gujarati)</option>
          </select>
        </div>
      </section>

    </div>

    <!-- Bottom Navigation Bar -->
    <nav class="w-full bg-white border-t border-slate-100 px-3 py-2 flex items-center justify-around text-[10px] font-semibold text-slate-500 z-30">
      <button onclick="switchTab('home')" id="nav-home" class="nav-tab-btn flex flex-col items-center gap-1 text-indigo-600">
        <span class="text-base">🏠</span>
        <span>Home</span>
      </button>
      <button onclick="switchTab('create')" id="nav-create" class="nav-tab-btn flex flex-col items-center gap-1">
        <span class="text-base">✨</span>
        <span>Create</span>
      </button>
      <button onclick="switchTab('events')" id="nav-events" class="nav-tab-btn flex flex-col items-center gap-1">
        <span class="text-base">📅</span>
        <span>Events</span>
      </button>
      <button onclick="switchTab('templates')" id="nav-templates" class="nav-tab-btn flex flex-col items-center gap-1">
        <span class="text-base">🎨</span>
        <span>Templates</span>
      </button>
      <button onclick="switchTab('video')" id="nav-video" class="nav-tab-btn flex flex-col items-center gap-1">
        <span class="text-base">🎬</span>
        <span>4K Video</span>
      </button>
      <button onclick="switchTab('profile')" id="nav-profile" class="nav-tab-btn flex flex-col items-center gap-1">
        <span class="text-base">👤</span>
        <span>Profile</span>
      </button>
    </nav>
  </main>

  <!-- Notification Toast -->
  <div id="toast" class="fixed bottom-6 z-50 px-4 py-2.5 rounded-xl bg-slate-900 text-white text-xs font-semibold shadow-xl transition-all duration-300 transform translate-y-20 opacity-0 pointer-events-none flex items-center gap-2">
    <span id="toast-icon">✓</span>
    <span id="toast-msg">Action completed</span>
  </div>

  <script>
    // In-memory frontend application state
    const state = {
      events: ${JSON.stringify(events)},
      activeEventId: 'evt-1',
      wizardStep: 1,
      selectedOccasion: 'Wedding',
      aiTone: 'Warm',
      cardTheme: 'royal-burgundy',
      selectedGuestIds: ['g1', 'g2', 'g3', 'g4', 'g5'],
      activePersonalizeGuestId: 'g1',
      deliveryFormat: 'card',
      isVideoPlaying: false,
      videoFrame: 1,
      videoInterval: null,
      isMobileFrame: true,
      brandName: 'InviteX',
      brandTagline: 'Create. Personalize. Invite.'
    };

    function showToast(msg, icon = '✓') {
      const toast = document.getElementById('toast');
      document.getElementById('toast-msg').textContent = msg;
      document.getElementById('toast-icon').textContent = icon;
      toast.classList.remove('translate-y-20', 'opacity-0');
      setTimeout(() => {
        toast.classList.add('translate-y-20', 'opacity-0');
      }, 2500);
    }

    function toggleViewMode() {
      const shell = document.getElementById('phone-shell');
      const btn = document.getElementById('view-mode-btn');
      state.isMobileFrame = !state.isMobileFrame;
      if (state.isMobileFrame) {
        shell.className = "w-full max-w-[430px] min-h-[820px] bg-white rounded-[38px] shadow-2xl border-[8px] border-slate-900 overflow-hidden flex flex-col relative transition-all duration-300";
        btn.innerHTML = '<span>📱 Mobile Frame</span>';
      } else {
        shell.className = "w-full max-w-4xl min-h-[820px] bg-white rounded-2xl shadow-xl border border-slate-200 overflow-hidden flex flex-col relative transition-all duration-300";
        btn.innerHTML = '<span>🖥️ Full View</span>';
      }
    }

    function switchTab(tabId) {
      // Hide all tabs
      ['home', 'create', 'events', 'templates', 'video', 'profile'].forEach(t => {
        const tabEl = document.getElementById('tab-' + t);
        if (tabEl) tabEl.classList.add('hidden');
        const navEl = document.getElementById('nav-' + t);
        if (navEl) navEl.classList.remove('text-indigo-600');
      });

      // Show selected tab
      const targetTab = document.getElementById('tab-' + tabId);
      if (targetTab) targetTab.classList.remove('hidden');
      const targetNav = document.getElementById('nav-' + tabId);
      if (targetNav) targetNav.classList.add('text-indigo-600');

      const titles = {
        home: 'InviteX Home',
        create: 'Create Invitation',
        events: 'Events & RSVP Tracker',
        templates: 'Curated Templates',
        video: '4K AI Video Studio',
        profile: 'Profile & Branding'
      };
      document.getElementById('screen-title').textContent = titles[tabId] || 'InviteX';
      
      if (tabId === 'events') {
        renderEventsDashboard();
      }
    }

    // ================= WIZARD LOGIC =================
    function startNewWizard() {
      state.wizardStep = 1;
      updateWizardUI();
      switchTab('create');
    }

    function startWizardWithOccasion(occ) {
      selectOccasion(occ);
      state.wizardStep = 2;
      updateWizardUI();
      switchTab('create');
    }

    function selectOccasion(occ) {
      state.selectedOccasion = occ;
      showToast(\`Selected \${occ} celebration\`);
      generateAiWording();
      updateCardPreview();
    }

    function wizardNext() {
      if (state.wizardStep < 7) {
        state.wizardStep++;
        updateWizardUI();
      } else {
        // Complete & Save
        showToast('Invitation finalized! Added to Events.');
        switchTab('events');
      }
    }

    function wizardPrev() {
      if (state.wizardStep > 1) {
        state.wizardStep--;
        updateWizardUI();
      }
    }

    function updateWizardUI() {
      for (let i = 1; i <= 7; i++) {
        const el = document.getElementById(\`wizard-step-\${i}\`);
        if (el) el.classList.toggle('hidden', i !== state.wizardStep);
      }
      const pct = Math.round((state.wizardStep / 7) * 100);
      document.getElementById('wizard-progress-bar').style.width = pct + '%';
      document.getElementById('wizard-step-percent').textContent = pct + '%';
      
      const stepNames = [
        'Occasion', 'Event Details', 'AI Wording', 'Card Designer', 
        'Select Guests', 'Personalization', 'Share & Dispatch'
      ];
      document.getElementById('wizard-step-label').textContent = \`Step \${state.wizardStep} of 7: \${stepNames[state.wizardStep - 1]}\`;
      
      const nextBtn = document.getElementById('wizard-next-btn');
      if (state.wizardStep === 7) {
        nextBtn.textContent = 'Finish & Track RSVP 🎉';
      } else {
        nextBtn.textContent = 'Continue →';
      }

      if (state.wizardStep === 3) generateAiWording();
      if (state.wizardStep === 4) updateCardPreview();
      if (state.wizardStep === 5) renderContactsList();
      if (state.wizardStep === 6) renderPersonalizationEngine();
      if (state.wizardStep === 7) updateSharePreview();
    }

    function setAiTone(tone) {
      state.aiTone = tone;
      document.querySelectorAll('.tone-btn').forEach(b => {
        if (b.textContent === tone) {
          b.className = 'tone-btn px-2.5 py-1 rounded-lg bg-indigo-600 text-white font-medium';
        } else {
          b.className = 'tone-btn px-2.5 py-1 rounded-lg bg-white border border-slate-200 text-slate-700 font-medium';
        }
      });
      generateAiWording();
    }

    function generateAiWording() {
      const host = document.getElementById('input-host').value || 'The Host Family';
      const title = document.getElementById('input-title').value || 'Special Celebration';
      const venue = document.getElementById('input-venue').value || 'Our Residence';
      const date = document.getElementById('input-date').value || '18 Nov 2026';
      
      let wording = '';
      if (state.aiTone === 'Warm') {
        wording = \`Together with their families, \${host} warmly invite you to celebrate the joyous occasion of \${title}. Please join us at \${venue} on \${date} for an unforgettable gathering filled with laughter, love, and cherished moments!\`;
      } else if (state.aiTone === 'Formal') {
        wording = \`Mr. & Mrs. \${host} request the honor of your gracious presence at the ceremony of \${title} on \${date} at \${venue}. Your esteemed attendance will add true solemnity and honor to this auspicious event.\`;
      } else if (state.aiTone === 'Royal') {
        wording = \`With the blessings of Almighty & cherished ancestors, \${host} solicit your benign presence and auspicious blessings on the regal celebration of \${title} at \${venue}. An evening of royal grandeur awaits.\`;
      } else {
        wording = \`Get ready to celebrate! \${host} are throwing an unforgettable celebration for \${title} on \${date} at \${venue}. Bring your best energy and dance moves!\`;
      }
      document.getElementById('ai-wording-output').value = wording;
      updateCardPreview();
    }

    function applyTransform(type) {
      const box = document.getElementById('ai-wording-output');
      let text = box.value;
      if (type === 'shorter') {
        text = text.split('. ')[0] + '. Looking forward to having you with us!';
      } else if (type === 'rhyme') {
        text = "Music in the air, joyous cheers everywhere! Join us for a magical evening beyond compare.";
      } else if (type === 'hindi') {
        text = "सपरिवार सादर आमंत्रण! ईश्वर की कृपा से हमारे प्रिय आयोजन में आपकी गरिमामयी उपस्थिति प्रार्थनीय है। कृपया पधारकर हमें अनुग्रहित करें।";
      } else if (type === 'spanish') {
        text = "¡Nos complace invitarles a celebrar este día tan especial con nosotros! Su presencia hará que nuestra celebración sea inolvidable.";
      }
      box.value = text;
      showToast(\`Applied \${type} transform\`);
      updateCardPreview();
    }

    function setCardTheme(theme) {
      state.cardTheme = theme;
      const preview = document.getElementById('card-preview-wrapper');
      if (theme === 'royal-burgundy') {
        preview.className = "relative rounded-2xl p-5 shadow-xl border-2 border-amber-400/80 transition-all bg-gradient-to-b from-[#2B0914] via-[#1A050B] to-[#0D0205] text-amber-100 text-center flex flex-col items-center justify-between min-h-[340px]";
        document.getElementById('card-motif-icon').textContent = '🪔';
      } else if (theme === 'minimal-slate') {
        preview.className = "relative rounded-2xl p-5 shadow-xl border-2 border-slate-700 transition-all bg-gradient-to-b from-slate-900 to-slate-950 text-white text-center flex flex-col items-center justify-between min-h-[340px]";
        document.getElementById('card-motif-icon').textContent = '✨';
      } else if (theme === 'emerald-luxe') {
        preview.className = "relative rounded-2xl p-5 shadow-xl border-2 border-emerald-400 transition-all bg-gradient-to-b from-emerald-950 via-slate-950 to-emerald-950 text-emerald-100 text-center flex flex-col items-center justify-between min-h-[340px]";
        document.getElementById('card-motif-icon').textContent = '🌸';
      }
      updateCardPreview();
    }

    function updateCardPreview() {
      document.getElementById('card-host-text').textContent = document.getElementById('input-host').value || 'The Hosts';
      document.getElementById('card-title-text').textContent = document.getElementById('input-title').value || 'Ceremony';
      document.getElementById('card-body-text').textContent = document.getElementById('ai-wording-output')?.value || 'Please join us for an evening of joyous celebrations.';
      document.getElementById('card-date-time-text').textContent = \`\${document.getElementById('input-date').value} • \${document.getElementById('input-time').value}\`;
      document.getElementById('card-venue-text').textContent = document.getElementById('input-venue').value;
      document.getElementById('card-rsvp-deadline').textContent = \`RSVP by \${document.getElementById('input-rsvp-by').value}\`;
    }

    function renderContactsList() {
      const activeEvt = state.events.find(e => e.id === state.activeEventId);
      const container = document.getElementById('wizard-contacts-list');
      if (!activeEvt || !container) return;
      
      container.innerHTML = activeEvt.guests.map(g => {
        const isChecked = state.selectedGuestIds.includes(g.id);
        return \`
          <div onclick="toggleGuestSelect('\${g.id}')" class="p-3 bg-white rounded-xl border \${isChecked ? 'border-indigo-600 bg-indigo-50/40' : 'border-slate-200'} flex items-center justify-between cursor-pointer transition">
            <div class="flex items-center gap-2.5">
              <input type="checkbox" \${isChecked ? 'checked' : ''} class="w-4 h-4 text-indigo-600 rounded">
              <div>
                <div class="font-bold text-xs text-slate-800 flex items-center gap-1.5">
                  <span>\${g.name}</span>
                  \${g.isVip ? '<span class="px-1.5 py-0.2 rounded bg-amber-100 text-amber-800 text-[9px] font-bold">VIP</span>' : ''}
                </div>
                <div class="text-[10px] text-slate-500">\${g.group} • \${g.diet}</div>
              </div>
            </div>
            <span class="text-xs font-semibold text-slate-400">\${g.plusOnes > 0 ? '+' + g.plusOnes : 'Solo'}</span>
          </div>
        \`;
      }).join('');
    }

    function toggleGuestSelect(id) {
      if (state.selectedGuestIds.includes(id)) {
        state.selectedGuestIds = state.selectedGuestIds.filter(x => x !== id);
      } else {
        state.selectedGuestIds.push(id);
      }
      renderContactsList();
    }

    function filterGuests(group) {
      document.querySelectorAll('.guest-filter-btn').forEach(b => {
        if (b.textContent.includes(group)) {
          b.className = 'guest-filter-btn px-3 py-1 rounded-full bg-indigo-600 text-white font-medium whitespace-nowrap';
        } else {
          b.className = 'guest-filter-btn px-3 py-1 rounded-full bg-white border border-slate-200 text-slate-700 font-medium whitespace-nowrap';
        }
      });
      // Filter rendering
      const activeEvt = state.events.find(e => e.id === state.activeEventId);
      const container = document.getElementById('wizard-contacts-list');
      const filtered = group === 'All' ? activeEvt.guests : activeEvt.guests.filter(g => g.group === group);
      container.innerHTML = filtered.map(g => {
        const isChecked = state.selectedGuestIds.includes(g.id);
        return \`
          <div onclick="toggleGuestSelect('\${g.id}')" class="p-3 bg-white rounded-xl border \${isChecked ? 'border-indigo-600 bg-indigo-50/40' : 'border-slate-200'} flex items-center justify-between cursor-pointer transition">
            <div class="flex items-center gap-2.5">
              <input type="checkbox" \${isChecked ? 'checked' : ''} class="w-4 h-4 text-indigo-600 rounded">
              <div>
                <div class="font-bold text-xs text-slate-800">\${g.name}</div>
                <div class="text-[10px] text-slate-500">\${g.group} • \${g.diet}</div>
              </div>
            </div>
            <span class="text-xs font-semibold text-slate-400">\${g.plusOnes > 0 ? '+' + g.plusOnes : 'Solo'}</span>
          </div>
        \`;
      }).join('');
    }

    function renderPersonalizationEngine() {
      const activeEvt = state.events.find(e => e.id === state.activeEventId);
      const selector = document.getElementById('personalize-guest-selector');
      const editor = document.getElementById('active-guest-editor');
      if (!activeEvt || !selector || !editor) return;

      selector.innerHTML = activeEvt.guests.map(g => {
        const isSelected = g.id === state.activePersonalizeGuestId;
        return \`
          <button onclick="setActivePersonalizeGuest('\${g.id}')" class="px-3 py-1.5 rounded-xl text-xs font-semibold whitespace-nowrap border transition \${isSelected ? 'bg-indigo-600 text-white border-indigo-600 shadow-sm' : 'bg-white text-slate-700 border-slate-200'}">
            \${g.name.split(' ')[0]}
          </button>
        \`;
      }).join('');

      const g = activeEvt.guests.find(x => x.id === state.activePersonalizeGuestId) || activeEvt.guests[0];
      editor.innerHTML = \`
        <div class="flex items-center justify-between border-b border-slate-100 pb-2">
          <div>
            <span class="text-[10px] text-indigo-600 font-bold uppercase">Customizing Invitation For:</span>
            <h4 class="font-bold text-sm text-slate-900">\${g.name}</h4>
          </div>
          <span class="px-2 py-0.5 rounded bg-slate-100 text-slate-600 font-semibold">\${g.group}</span>
        </div>
        <div>
          <label class="block font-semibold text-slate-700 mb-1">Individual Salutation Header</label>
          <input id="guest-salutation" type="text" value="\${g.salutation}" oninput="updateGuestField('\${g.id}', 'salutation', this.value)" class="w-full px-3 py-2 rounded-xl border border-slate-200 focus:border-indigo-600 outline-none">
        </div>
        <div>
          <label class="block font-semibold text-slate-700 mb-1">Personal Handwritten Note</label>
          <textarea rows="2" oninput="updateGuestField('\${g.id}', 'personalMsg', this.value)" class="w-full px-3 py-2 rounded-xl border border-slate-200 focus:border-indigo-600 outline-none leading-relaxed">\${g.personalMsg}</textarea>
        </div>
        <div class="grid grid-cols-2 gap-2">
          <div>
            <label class="block font-semibold text-slate-700 mb-1">Dietary Tag</label>
            <select onchange="updateGuestField('\${g.id}', 'diet', this.value)" class="w-full px-2.5 py-1.5 rounded-xl border border-slate-200 outline-none">
              <option \${g.diet === 'Vegetarian' ? 'selected' : ''}>Vegetarian</option>
              <option \${g.diet === 'Non-Vegetarian' ? 'selected' : ''}>Non-Vegetarian</option>
              <option \${g.diet === 'Jain' ? 'selected' : ''}>Jain</option>
              <option \${g.diet === 'Vegan' ? 'selected' : ''}>Vegan</option>
            </select>
          </div>
          <div>
            <label class="block font-semibold text-slate-700 mb-1">Plus-Ones</label>
            <select onchange="updateGuestField('\${g.id}', 'plusOnes', parseInt(this.value))" class="w-full px-2.5 py-1.5 rounded-xl border border-slate-200 outline-none">
              <option value="0" \${g.plusOnes === 0 ? 'selected' : ''}>None (Solo)</option>
              <option value="1" \${g.plusOnes === 1 ? 'selected' : ''}>+1 Guest</option>
              <option value="2" \${g.plusOnes === 2 ? 'selected' : ''}>+2 Guests</option>
              <option value="3" \${g.plusOnes === 3 ? 'selected' : ''}>+3 (Family)</option>
            </select>
          </div>
        </div>
      \`;
    }

    function setActivePersonalizeGuest(id) {
      state.activePersonalizeGuestId = id;
      renderPersonalizationEngine();
    }

    function updateGuestField(guestId, field, val) {
      const activeEvt = state.events.find(e => e.id === state.activeEventId);
      if (activeEvt) {
        const g = activeEvt.guests.find(x => x.id === guestId);
        if (g) g[field] = val;
      }
    }

    function selectFormat(fmt) {
      state.deliveryFormat = fmt;
      ['card', 'text', 'video'].forEach(f => {
        const b = document.getElementById(\`fmt-\${f}-btn\`);
        if (f === fmt) {
          b.className = 'p-2.5 rounded-xl border-2 border-indigo-600 bg-indigo-50 font-bold text-indigo-900';
        } else {
          b.className = 'p-2.5 rounded-xl border border-slate-200 bg-white font-medium text-slate-700';
        }
      });
      updateSharePreview();
    }

    function updateSharePreview() {
      const activeEvt = state.events.find(e => e.id === state.activeEventId);
      const g = activeEvt?.guests.find(x => x.id === state.activePersonalizeGuestId) || activeEvt?.guests[0];
      const host = document.getElementById('input-host')?.value || 'The Kapoors';
      const title = document.getElementById('input-title')?.value || 'Celebration';
      const date = document.getElementById('input-date')?.value || '18 Nov 2026';
      const venue = document.getElementById('input-venue')?.value || 'The Leela Palace';

      const shareText = \`\${g?.salutation || 'Dear Friend'} ✨

\${g?.personalMsg || 'We would be honored by your presence.'}

\${host} cordially invite you to celebrate:
🌟 \${title}
📅 Date: \${date}
📍 Venue: \${venue}

👉 View your personalized digital card & RSVP in 1-click:
https://invitex.app/e/\${state.activeEventId}?g=\${g?.id || 'g1'}\`;

      document.getElementById('share-preview-text').textContent = shareText;
    }

    function shareWhatsApp() {
      showToast('Opening WhatsApp with personalized invitation...');
    }

    function copyShareLink() {
      navigator.clipboard?.writeText(\`https://invitex.app/e/\${state.activeEventId}\`);
      showToast('Personalized RSVP link copied to clipboard!');
    }

    function showQrModal() {
      showToast('QR Code generated! Scan with camera to RSVP.', '📱');
    }

    // ================= EVENTS & RSVP DASHBOARD =================
    function renderEventsDashboard() {
      const dropdown = document.getElementById('events-dropdown');
      dropdown.innerHTML = state.events.map(e => \`
        <option value="\${e.id}" \${e.id === state.activeEventId ? 'selected' : ''}>\${e.title}</option>
      \`).join('');

      const curEvt = state.events.find(e => e.id === state.activeEventId);
      if (!curEvt) return;

      const attending = curEvt.guests.filter(g => g.rsvp === 'Attending').length;
      const maybe = curEvt.guests.filter(g => g.rsvp === 'Maybe').length;
      const declined = curEvt.guests.filter(g => g.rsvp === 'Declined').length;
      const total = curEvt.guests.length;

      document.getElementById('kpi-total').textContent = total;
      document.getElementById('kpi-attending').textContent = attending;
      document.getElementById('kpi-maybe').textContent = maybe;
      document.getElementById('kpi-declined').textContent = declined;

      // Dietary
      const veg = curEvt.guests.filter(g => g.diet === 'Vegetarian').length;
      const nonveg = curEvt.guests.filter(g => g.diet === 'Non-Vegetarian').length;
      const jain = curEvt.guests.filter(g => g.diet === 'Jain').length;

      document.getElementById('diet-veg-count').textContent = veg + ' meals';
      document.getElementById('diet-veg-bar').style.width = Math.round((veg / total) * 100) + '%';
      
      document.getElementById('diet-nonveg-count').textContent = nonveg + ' meals';
      document.getElementById('diet-nonveg-bar').style.width = Math.round((nonveg / total) * 100) + '%';
      
      document.getElementById('diet-jain-count').textContent = jain + ' meals';
      document.getElementById('diet-jain-bar').style.width = Math.round((jain / total) * 100) + '%';

      // Guest list
      const listEl = document.getElementById('events-guests-list');
      listEl.innerHTML = curEvt.guests.map(g => {
        let badgeColor = 'bg-amber-100 text-amber-800';
        if (g.rsvp === 'Attending') badgeColor = 'bg-emerald-100 text-emerald-800';
        if (g.rsvp === 'Declined') badgeColor = 'bg-rose-100 text-rose-800';
        return \`
          <div class="p-3 bg-white rounded-xl border border-slate-200 flex items-center justify-between">
            <div>
              <div class="font-bold text-xs text-slate-800 flex items-center gap-1.5">
                <span>\${g.name}</span>
                \${g.isVip ? '<span class="text-[9px] px-1 bg-amber-100 text-amber-700 rounded font-bold">VIP</span>' : ''}
              </div>
              <div class="text-[10px] text-slate-500">\${g.diet} • \${g.plusOnes > 0 ? '+' + g.plusOnes + ' Guests' : 'Solo'}</div>
            </div>
            <span class="px-2 py-0.5 rounded-full text-[10px] font-bold \${badgeColor}">\${g.rsvp}</span>
          </div>
        \`;
      }).join('');
    }

    function changeActiveEvent(id) {
      state.activeEventId = id;
      renderEventsDashboard();
    }

    function simulateNewRsvp() {
      const curEvt = state.events.find(e => e.id === state.activeEventId);
      if (curEvt) {
        curEvt.guests.push({
          id: 'g' + (curEvt.guests.length + 1),
          name: 'Sunil & Sunidhi Saxena',
          group: 'Friends',
          salutation: 'Dear Sunil & Sunidhi',
          personalMsg: 'Thrilled to join your wonderful celebrations!',
          rsvp: 'Attending',
          plusOnes: 1,
          diet: 'Vegetarian',
          isVip: false
        });
        renderEventsDashboard();
        showToast('Guest Saxena Family just RSVPed Attending (+1)!', '🎉');
      }
    }

    function renderHomeEvents() {
      const container = document.getElementById('home-events-list');
      if (!container) return;
      container.innerHTML = state.events.map(e => {
        const attending = e.guests.filter(g => g.rsvp === 'Attending').length;
        const total = e.guests.length;
        const pct = Math.round((attending / total) * 100);
        return \`
          <div onclick="selectHomeEvent('\${e.id}')" class="p-3.5 bg-white rounded-2xl border border-slate-200 shadow-sm cursor-pointer hover:border-indigo-400 transition space-y-2">
            <div class="flex items-center justify-between">
              <span class="text-[10px] font-bold px-2 py-0.5 rounded bg-indigo-50 text-indigo-700">\${e.occasion}</span>
              <span class="text-[11px] font-semibold text-slate-500">\${e.date}</span>
            </div>
            <h4 class="font-bold text-xs text-slate-900">\${e.title}</h4>
            <div>
              <div class="flex justify-between text-[10px] text-slate-500 mb-1">
                <span>RSVP Response Rate</span>
                <span class="font-bold text-slate-700">\${pct}% (\${attending}/\${total})</span>
              </div>
              <div class="w-full h-1 bg-slate-100 rounded-full overflow-hidden">
                <div class="h-full bg-emerald-500 rounded-full" style="width: \${pct}%"></div>
              </div>
            </div>
          </div>
        \`;
      }).join('');
    }

    function selectHomeEvent(id) {
      state.activeEventId = id;
      switchTab('events');
    }

    function useTemplate(theme) {
      setCardTheme(theme);
      showToast('Loaded template design into Creation Wizard!');
      switchTab('create');
      state.wizardStep = 4;
      updateWizardUI();
    }

    // ================= 4K AI VIDEO STUDIO =================
    function toggleVideoPlay() {
      state.isVideoPlaying = !state.isVideoPlaying;
      const btn = document.getElementById('video-play-btn');
      if (state.isVideoPlaying) {
        btn.textContent = '⏸';
        state.videoInterval = setInterval(() => {
          state.videoFrame = (state.videoFrame % 3) + 1;
          renderVideoFrame(state.videoFrame);
        }, 3000);
      } else {
        btn.textContent = '▶';
        clearInterval(state.videoInterval);
      }
    }

    function restartVideo() {
      state.videoFrame = 1;
      renderVideoFrame(1);
    }

    function renderVideoFrame(frame) {
      const slide = document.getElementById('video-slide-content');
      const progress = document.getElementById('video-progress');
      const timer = document.getElementById('video-timer');
      if (frame === 1) {
        slide.innerHTML = \`
          <div class="text-4xl animate-bounce">💍</div>
          <p class="text-[11px] uppercase tracking-widest text-amber-300 font-serif">Together With Families</p>
          <h2 class="font-royal text-xl font-bold text-amber-100">Aarav & Diya</h2>
          <p class="text-xs text-slate-300 italic font-serif">Invite you to celebrate their Sangeet Night</p>
        \`;
        progress.style.width = '33%';
        timer.textContent = '00:04 / 00:15';
      } else if (frame === 2) {
        slide.innerHTML = \`
          <div class="text-4xl">🪔</div>
          <p class="text-[11px] uppercase tracking-widest text-amber-300 font-serif">An Evening of Melody</p>
          <h2 class="font-royal text-xl font-bold text-amber-100">18 November 2026</h2>
          <p class="text-xs text-slate-300 italic font-serif">The Leela Palace, Grand Ballroom</p>
        \`;
        progress.style.width = '66%';
        timer.textContent = '00:09 / 00:15';
      } else {
        slide.innerHTML = \`
          <div class="text-4xl">🥂</div>
          <p class="text-[11px] uppercase tracking-widest text-amber-300 font-serif">Please Join Us</p>
          <h2 class="font-royal text-xl font-bold text-amber-100">RSVP Online Today</h2>
          <p class="text-xs text-slate-300 italic font-serif">Your presence makes our day complete</p>
        \`;
        progress.style.width = '100%';
        timer.textContent = '00:15 / 00:15';
      }
    }

    function toggleAudioTrack() {
      showToast('Toggled background music soundtrack');
    }

    function simulateExportVideo() {
      showToast('Rendering 4K 60fps MP4 video... Ready in 5 seconds', '🎬');
      setTimeout(() => {
        showToast('4K Video rendered successfully! Ready to download.', '✓');
      }, 4000);
    }

    // ================= BRANDING & WHITE-LABEL CONTROLS =================
    function updateBrandName(name) {
      state.brandName = name || 'InviteX';
      document.getElementById('brand-name-display').textContent = state.brandName;
      document.title = state.brandName + ' - Digital Invitation Mobile App';
    }

    function updateBrandTagline(tagline) {
      state.brandTagline = tagline || 'Create. Personalize. Invite.';
      document.getElementById('brand-tagline-display').textContent = state.brandTagline;
    }

    function setBrandThemeColor(color, label) {
      document.documentElement.style.setProperty('--brand-primary', color);
      showToast(\`Switched theme accent to \${label}\`);
    }

    // Initial Load
    document.addEventListener('DOMContentLoaded', () => {
      renderHomeEvents();
      renderEventsDashboard();
      updateWizardUI();
    });
  </script>
</body>
</html>
`;

const server = http.createServer((req, res) => {
  const url = req.url.split('?')[0];

  // Route: APK Download
  if (url === '/api/download-apk') {
    const apkPath = path.join(__dirname, '.build-outputs', 'app-debug.apk');
    if (fs.existsSync(apkPath)) {
      const stat = fs.statSync(apkPath);
      res.writeHead(200, {
        'Content-Type': 'application/vnd.android.package-archive',
        'Content-Length': stat.size,
        'Content-Disposition': 'attachment; filename="InviteX-v1.0-debug.apk"'
      });
      return fs.createReadStream(apkPath).pipe(res);
    } else {
      res.writeHead(404, { 'Content-Type': 'text/plain' });
      return res.end('APK not found in .build-outputs');
    }
  }

  // Route: Events API
  if (url === '/api/events') {
    res.writeHead(200, { 'Content-Type': 'application/json' });
    return res.end(JSON.stringify(events));
  }

  // Route: Health
  if (url === '/api/health') {
    res.writeHead(200, { 'Content-Type': 'application/json' });
    return res.end(JSON.stringify({ status: 'healthy', port: PORT, app: 'InviteX' }));
  }

  // Default: Serve Main Application HTML
  res.writeHead(200, {
    'Content-Type': 'text/html; charset=utf-8',
    'Cache-Control': 'no-cache'
  });
  res.end(HTML_CONTENT);
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`InviteX application listening on port ${PORT}`);
});
