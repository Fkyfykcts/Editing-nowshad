package com.example.data

import com.example.R

object TemplateCatalog {
    val allTemplates: List<EditingTemplate> = listOf(
        EditingTemplate(
            id = "space_cinematic",
            number = 1,
            name = "Space Cinematic",
            subtitle = "Deep nebula & cosmic rim glow",
            category = TemplateCategory.SCI_FI,
            prompt = "Transform this portrait into a breathtaking deep-space cinematic movie still. Surreal luminous cyan and violet nebula clouds swirling behind the subject, dramatic rim lighting sculpting jawline and hair, subtle floating stardust particles, ultra-detailed photorealistic cinema grading.",
            accentHex = "#22D3EE", secondaryHex = "#A855F7", baseHex = "#060B1F",
            motif = TemplateMotif.ORBIT, previewDrawable = R.drawable.img_hero_cinematic_1798636915770,
            popular = true, trending = true
        ),
        EditingTemplate(
            id = "astronaut_poster",
            number = 2,
            name = "Astronaut Poster",
            subtitle = "Reflective helmet & orbit stars",
            category = TemplateCategory.SCI_FI,
            prompt = "Place the exact person inside an ultra-realistic obsidian astronaut suit and clear illuminated space helmet. Preserve face clearly inside the visor with cyan galaxy reflections dancing on the curved glass, deep cosmic void backdrop, IMAX theatrical lighting.",
            accentHex = "#38BDF8", secondaryHex = "#6366F1", baseHex = "#050919",
            motif = TemplateMotif.ORBIT, previewDrawable = R.drawable.img_tpl_space_astronaut_1798636918138,
            popular = true, trending = true
        ),
        EditingTemplate(
            id = "dark_aesthetic",
            number = 3,
            name = "Dark Aesthetic",
            subtitle = "Velvet obsidian & moody shadows",
            category = TemplateCategory.CINEMATIC,
            prompt = "Grade and transform into a brooding dark-aesthetic editorial portrait. Deep obsidian charcoal shadows, cool slate highlights, minimal dark moody backdrop, subtle chiaroscuro directional light accentuating facial structure.",
            accentHex = "#64748B", secondaryHex = "#3B82F6", baseHex = "#04060E",
            motif = TemplateMotif.VIGNETTE, popular = true
        ),
        EditingTemplate(
            id = "bw_portrait",
            number = 4,
            name = "Black & White Portrait",
            subtitle = "Timeless monochrome silver print",
            category = TemplateCategory.PORTRAIT,
            prompt = "Convert into a gallery-grade black and white fine-art portrait. Crisp silver gelatin contrast, velvety deep blacks, luminous skin midtones, dramatic Leica monochrome studio lighting and subtle tonal depth.",
            accentHex = "#E2E8F0", secondaryHex = "#64748B", baseHex = "#090B10",
            motif = TemplateMotif.VIGNETTE, popular = true
        ),
        EditingTemplate(
            id = "anime_style",
            number = 5,
            name = "Anime Style",
            subtitle = "Sharp cel-shaded studio illustration",
            category = TemplateCategory.ANIME,
            prompt = "Reimagine the exact person as a high-budget modern Japanese anime movie portrait while preserving hair silhouette, expression, and recognizable facial identity. Crisp cel shading, expressive eyes, twilight sky bokeh, Makoto Shinkai luminous atmosphere.",
            accentHex = "#C084FC", secondaryHex = "#38BDF8", baseHex = "#0F1030",
            motif = TemplateMotif.PRISM, previewDrawable = R.drawable.img_tpl_anime_gold_1798636918976,
            popular = true, trending = true
        ),
        EditingTemplate(
            id = "anime_golden_eyes",
            number = 6,
            name = "Anime Golden Eyes",
            subtitle = "Luminous amber gaze & violet aura",
            category = TemplateCategory.ANIME,
            prompt = "Transform into a dramatic dark-fantasy anime portrait keeping the subject's recognizable face. Subtle luminous glowing golden eyes, midnight violet aura wisps curling around shoulders, floating golden ember sparks, sharp studio anime rendering.",
            accentHex = "#FBBF24", secondaryHex = "#A855F7", baseHex = "#0A071A",
            motif = TemplateMotif.EMBERS, previewDrawable = R.drawable.img_tpl_anime_gold_1798636918976,
            trending = true, newlyAdded = true
        ),
        EditingTemplate(
            id = "cyberpunk",
            number = 7,
            name = "Cyberpunk",
            subtitle = "Rain-slicked futuristic neon street",
            category = TemplateCategory.NEON,
            prompt = "Transform into a futuristic cyberpunk 2099 portrait on a rain-soaked neon metropolis street at night. Electric cyan and magenta signage reflections across cheekbones and jacket, atmospheric haze, anamorphic blue lens flare.",
            accentHex = "#22D3EE", secondaryHex = "#EC4899", baseHex = "#070B22",
            motif = TemplateMotif.NEON_GRID, previewDrawable = R.drawable.img_tpl_cyberpunk_neon_1798636917514,
            popular = true, trending = true
        ),
        EditingTemplate(
            id = "neon_blue",
            number = 8,
            name = "Neon Blue",
            subtitle = "Electric sapphire rim illumination",
            category = TemplateCategory.NEON,
            prompt = "Light the portrait with crisp electric blue and sapphire LED tube rim lighting against a deep midnight studio background. Specular blue skin highlights, clean contrast, glossy futuristic editorial vibe.",
            accentHex = "#3B82F6", secondaryHex = "#22D3EE", baseHex = "#040A1E",
            motif = TemplateMotif.HALO, previewDrawable = R.drawable.img_tpl_cyberpunk_neon_1798636917514,
            trending = true
        ),
        EditingTemplate(
            id = "neon_green",
            number = 9,
            name = "Neon Green",
            subtitle = "Emerald laser cyber illumination",
            category = TemplateCategory.NEON,
            prompt = "Wrap this portrait in vivid emerald and neon mint volumetric rim lighting on an obsidian dark studio background. Futuristic cyber atmosphere, sharp facial clarity, subtle translucent bokeh flares.",
            accentHex = "#10B981", secondaryHex = "#22D3EE", baseHex = "#03130E",
            motif = TemplateMotif.NEON_GRID, newlyAdded = true
        ),
        EditingTemplate(
            id = "neon_purple",
            number = 10,
            name = "Neon Purple",
            subtitle = "Ultraviolet glow & moody haze",
            category = TemplateCategory.NEON,
            prompt = "Re-light with vibrant ultraviolet and neon violet edge lights paired with cool cyan fill. Rich velvet shadows, dreamy atmospheric haze behind the subject, ultra-crisp music album cover aesthetic.",
            accentHex = "#A855F7", secondaryHex = "#EC4899", baseHex = "#110621",
            motif = TemplateMotif.HALO, popular = true
        ),
        EditingTemplate(
            id = "matrix_style",
            number = 11,
            name = "Matrix Style",
            subtitle = "Green phosphor rain & noir trench",
            category = TemplateCategory.SCI_FI,
            prompt = "Transform into an iconic cyber-noir digital rain scene. Subtle cascading emerald code bokeh softly out-of-focus behind the subject, greenish-cyan cinematic color grade, crisp dark shadows and sleek tailored jacket lighting.",
            accentHex = "#22C55E", secondaryHex = "#15803D", baseHex = "#020D08",
            motif = TemplateMotif.SCANLINES, popular = true
        ),
        EditingTemplate(
            id = "hacker_style",
            number = 12,
            name = "Hacker Style",
            subtitle = "Terminal glow & midnight anonymity",
            category = TemplateCategory.SCI_FI,
            prompt = "Place the subject in a dark futuristic command room lit softly by holographic blue and green terminal displays reflected in the eyes and jawline. Keep the face clearly recognizable with sleek dark streetwear lighting.",
            accentHex = "#34D399", secondaryHex = "#3B82F6", baseHex = "#040E12",
            motif = TemplateMotif.SCANLINES
        ),
        EditingTemplate(
            id = "gaming_poster",
            number = 13,
            name = "Gaming Poster",
            subtitle = "Esports key-art & energy shards",
            category = TemplateCategory.EFFECTS,
            prompt = "Create an explosive AAA esports key-art poster featuring this person. Diagonal electric cyan and purple geometric light shards, intense rim lighting, crisp dramatic micro-contrast, heroic camera angle.",
            accentHex = "#38BDF8", secondaryHex = "#A855F7", baseHex = "#070C20",
            motif = TemplateMotif.LIGHTNING, trending = true
        ),
        EditingTemplate(
            id = "professional_portrait",
            number = 14,
            name = "Professional Portrait",
            subtitle = "Executive studio polish & bokeh",
            category = TemplateCategory.PORTRAIT,
            prompt = "Elevate into a pristine executive studio portrait. Clean dark navy gradient backdrop, flattering softbox key light, crisp catchlights in the eyes, refined skin texture, natural authentic expression preserved.",
            accentHex = "#60A5FA", secondaryHex = "#CBD5E1", baseHex = "#0A1224",
            motif = TemplateMotif.HALO, popular = true
        ),
        EditingTemplate(
            id = "movie_poster",
            number = 15,
            name = "Movie Poster",
            subtitle = "Teal & amber blockbuster grade",
            category = TemplateCategory.CINEMATIC,
            prompt = "Transform into a Hollywood theatrical movie poster portrait. Dramatic teal-and-amber cinematic color grade, atmospheric smoke, intense key lighting, crisp depth of field, epic widescreen cinema polish.",
            accentHex = "#F59E0B", secondaryHex = "#06B6D4", baseHex = "#071019",
            motif = TemplateMotif.SMOKE, popular = true, trending = true
        ),
        EditingTemplate(
            id = "superhero_style",
            number = 16,
            name = "Superhero Style",
            subtitle = "Heroic storm sky & armored rim",
            category = TemplateCategory.CINEMATIC,
            prompt = "Turn the subject into an epic cinematic superhero portrait with subtle dramatic storm clouds, electric blue backlit rim aura, heroic low-angle poise, photorealistic blockbuster costume-accent lighting while keeping their natural face intact.",
            accentHex = "#3B82F6", secondaryHex = "#F59E0B", baseHex = "#080E21",
            motif = TemplateMotif.LIGHTNING, popular = true
        ),
        EditingTemplate(
            id = "villain_edit",
            number = 17,
            name = "Villain Edit",
            subtitle = "Crimson shadow & menacing calm",
            category = TemplateCategory.CINEMATIC,
            prompt = "Re-light into a chilling anti-hero villain cinematic edit. High-contrast split shadows across the face, sharp crimson and cold steel rim light, rolling obsidian smoke background, intense theatrical gaze.",
            accentHex = "#F43F5E", secondaryHex = "#6366F1", baseHex = "#14040B",
            motif = TemplateMotif.SMOKE, trending = true
        ),
        EditingTemplate(
            id = "3d_typography",
            number = 18,
            name = "3D Typography",
            subtitle = "Layered editorial depth frame",
            category = TemplateCategory.EFFECTS,
            prompt = "Compose as a sleek modern graphic poster with deep layered atmospheric depth, glossy iridescent blue and purple studio backdrop, subtle geometric floating prisms framing the person cleanly with room for bold typography.",
            accentHex = "#818CF8", secondaryHex = "#22D3EE", baseHex = "#080B20",
            motif = TemplateMotif.PRISM, newlyAdded = true
        ),
        EditingTemplate(
            id = "luxury_portrait",
            number = 19,
            name = "Luxury Portrait",
            subtitle = "Sculpted gold & velvet dark",
            category = TemplateCategory.PORTRAIT,
            prompt = "Create an ultra-luxury haute editorial portrait. Warm champagne gold chiaroscuro rim light against rich obsidian velvet shadows, refined specular highlights, subtle floating gold bokeh dust, timeless magazine glamour.",
            accentHex = "#F59E0B", secondaryHex = "#FDE68A", baseHex = "#0F0B04",
            motif = TemplateMotif.GOLD_DUST, previewDrawable = R.drawable.img_tpl_royal_luxury_1798636917637,
            popular = true
        ),
        EditingTemplate(
            id = "vintage_film",
            number = 20,
            name = "Vintage Film",
            subtitle = "Kodak 35mm analog warmth",
            category = TemplateCategory.RETRO,
            prompt = "Apply an authentic 35mm Kodak Portra vintage film aesthetic. Subtle warm halation around highlights, rich organic film grain, gentle faded shadows, timeless nostalgic street-editorial look.",
            accentHex = "#D97706", secondaryHex = "#92400E", baseHex = "#161009",
            motif = TemplateMotif.VIGNETTE
        ),
        EditingTemplate(
            id = "rainy_night",
            number = 21,
            name = "Rainy Night",
            subtitle = "Wet glass reflections & bokeh",
            category = TemplateCategory.CINEMATIC,
            prompt = "Place the subject outdoors on a quiet rainy night street. Soft falling raindrops glistening in backlit streetlights, cool cyan and warm amber bokeh puddles, poetic moody neo-noir cinema atmosphere.",
            accentHex = "#38BDF8", secondaryHex = "#6366F1", baseHex = "#050B18",
            motif = TemplateMotif.RAINDROPS, trending = true
        ),
        EditingTemplate(
            id = "dark_shadow",
            number = 22,
            name = "Dark Shadow",
            subtitle = "Chiaroscuro silhouette contrast",
            category = TemplateCategory.CINEMATIC,
            prompt = "Craft a dramatic chiaroscuro portrait with delicate diagonal window-blind shadow bands falling across the scene. Deep velvety darks, crisp silver highlights revealing the subject's eyes and cheekbones.",
            accentHex = "#94A3B8", secondaryHex = "#334155", baseHex = "#05070B",
            motif = TemplateMotif.SCANLINES
        ),
        EditingTemplate(
            id = "glowing_eyes",
            number = 23,
            name = "Glowing Eyes",
            subtitle = "Luminous electric cyan irises",
            category = TemplateCategory.EFFECTS,
            prompt = "Give this portrait subtle hyper-realistic electric cyan glowing eyes casting a delicate cool light across the cheekbones while keeping natural facial identity and skin realism completely authentic against a moody dark indigo backdrop.",
            accentHex = "#22D3EE", secondaryHex = "#818CF8", baseHex = "#04081B",
            motif = TemplateMotif.HALO, trending = true, newlyAdded = true
        ),
        EditingTemplate(
            id = "smoke_effect",
            number = 24,
            name = "Smoke Effect",
            subtitle = "Illuminated blue & violet plumes",
            category = TemplateCategory.EFFECTS,
            prompt = "Wrap dynamic illuminated billows of sapphire blue and violet atmospheric smoke gracefully curling behind and beside the subject against pure obsidian black. Keep the face sharp, luminous, and cleanly framed.",
            accentHex = "#60A5FA", secondaryHex = "#A855F7", baseHex = "#060814",
            motif = TemplateMotif.SMOKE
        ),
        EditingTemplate(
            id = "fire_effect",
            number = 25,
            name = "Fire Effect",
            subtitle = "Drifting embers & molten rim light",
            category = TemplateCategory.EFFECTS,
            prompt = "Ignite the background with cinematic glowing orange-amber embers, rising heat haze, and dramatic warm rim light sculpting the subject's shoulders and jawline against a smoky dark slate night backdrop.",
            accentHex = "#F97316", secondaryHex = "#F43F5E", baseHex = "#170804",
            motif = TemplateMotif.EMBERS, popular = true
        ),
        EditingTemplate(
            id = "ice_effect",
            number = 26,
            name = "Ice Effect",
            subtitle = "Arctic frost & crystalline prism",
            category = TemplateCategory.EFFECTS,
            prompt = "Envelope the scene in crisp glacial cyan frost particles, subtle crystalline ice bokeh, and cool arctic backlit studio illumination against a deep midnight blue background. Sharp photorealistic finish.",
            accentHex = "#67E8F9", secondaryHex = "#38BDF8", baseHex = "#03101F",
            motif = TemplateMotif.PRISM, newlyAdded = true
        ),
        EditingTemplate(
            id = "blue_cinematic",
            number = 27,
            name = "Blue Cinematic",
            subtitle = "Anamorphic cold sapphire grade",
            category = TemplateCategory.CINEMATIC,
            prompt = "Apply a signature cold blue anamorphic cinema grade. Moody indigo shadows, crisp sky-blue key light, gentle atmospheric haze, ultra-clean feature film cinematography.",
            accentHex = "#3B82F6", secondaryHex = "#1D4ED8", baseHex = "#050B20",
            motif = TemplateMotif.AURORA
        ),
        EditingTemplate(
            id = "green_cinematic",
            number = 28,
            name = "Green Cinematic",
            subtitle = "Deep forest & jade film tone",
            category = TemplateCategory.CINEMATIC,
            prompt = "Grade into a lush moody jade-green cinematic portrait inspired by prestige sci-fi thrillers. Cool emerald highlights, shadowy teal background depth, rich organic contrast.",
            accentHex = "#10B981", secondaryHex = "#047857", baseHex = "#03120D",
            motif = TemplateMotif.AURORA
        ),
        EditingTemplate(
            id = "red_cinematic",
            number = 29,
            name = "Red Cinematic",
            subtitle = "Scarlet studio drama & glare",
            category = TemplateCategory.CINEMATIC,
            prompt = "Transform into a bold crimson-lit studio cinema portrait. Saturated scarlet rim glow balanced with deep obsidian darks and subtle warm highlights on the face for dramatic tension.",
            accentHex = "#EF4444", secondaryHex = "#991B1B", baseHex = "#160405",
            motif = TemplateMotif.HALO
        ),
        EditingTemplate(
            id = "golden_cinematic",
            number = 30,
            name = "Golden Cinematic",
            subtitle = "Sunset amber shafts & dust",
            category = TemplateCategory.CINEMATIC,
            prompt = "Bathe the portrait in warm golden-hour cinematic rays filtering through soft mist. Luminous amber hair rim light, deep warm chocolate shadows, drifting sunlit dust particles.",
            accentHex = "#F59E0B", secondaryHex = "#FDE047", baseHex = "#140D04",
            motif = TemplateMotif.GOLD_DUST, previewDrawable = R.drawable.img_tpl_royal_luxury_1798636917637,
            popular = true
        ),
        EditingTemplate(
            id = "double_exposure",
            number = 31,
            name = "Double Exposure",
            subtitle = "Mountain mist & starlight blend",
            category = TemplateCategory.EFFECTS,
            prompt = "Artistically blend the subject's crisp portrait silhouette with a dreamy nocturnal mountain pine forest and starry aurora night sky using fine-art double exposure compositing. Keep facial features sharp and expressive.",
            accentHex = "#22D3EE", secondaryHex = "#818CF8", baseHex = "#060D21",
            motif = TemplateMotif.AURORA, newlyAdded = true
        ),
        EditingTemplate(
            id = "glitch_effect",
            number = 32,
            name = "Glitch Effect",
            subtitle = "RGB chromatic scanline shift",
            category = TemplateCategory.EFFECTS,
            prompt = "Create a sleek controlled digital glitch portrait. Subtle cyan and magenta chromatic aberration echoes at the edges, crisp fine horizontal scanlines, dark cyber studio void while keeping the central face razor sharp.",
            accentHex = "#06B6D4", secondaryHex = "#EC4899", baseHex = "#070717",
            motif = TemplateMotif.CHROMATIC
        ),
        EditingTemplate(
            id = "futuristic_city",
            number = 33,
            name = "Futuristic City",
            subtitle = "Skyline hologram dusk view",
            category = TemplateCategory.SCI_FI,
            prompt = "Place the subject on a high glass balcony overlooking a breathtaking futuristic twilight megacity filled with glowing blue skyscrapers, soft flying light trails, and volumetric fog.",
            accentHex = "#38BDF8", secondaryHex = "#A855F7", baseHex = "#060A20",
            motif = TemplateMotif.NEON_GRID, previewDrawable = R.drawable.img_hero_cinematic_1798636915770
        ),
        EditingTemplate(
            id = "studio_portrait",
            number = 34,
            name = "Studio Portrait",
            subtitle = "Flawless octabox magazine light",
            category = TemplateCategory.PORTRAIT,
            prompt = "Re-photograph in a luxury high-fashion dark studio with large soft octabox lighting, sculpted natural cheek shadows, clean dark charcoal seamless sweep backdrop, ultra-sharp editorial lens clarity.",
            accentHex = "#CBD5E1", secondaryHex = "#38BDF8", baseHex = "#0B101D",
            motif = TemplateMotif.HALO
        ),
        EditingTemplate(
            id = "magazine_cover",
            number = 35,
            name = "Magazine Cover",
            subtitle = "Editorial framing & glossy finish",
            category = TemplateCategory.PORTRAIT,
            prompt = "Style as an iconic luxury fashion magazine cover shoot. Balanced high-contrast editorial lighting, refined tonal depth, clean negative space above the head for headline typography, razor-sharp crisp skin texture.",
            accentHex = "#F472B6", secondaryHex = "#60A5FA", baseHex = "#0D091D",
            motif = TemplateMotif.PRISM, trending = true
        ),
        EditingTemplate(
            id = "royal_portrait",
            number = 36,
            name = "Royal Portrait",
            subtitle = "Regal arch glow & gold accents",
            category = TemplateCategory.PORTRAIT,
            prompt = "Place the subject inside a majestic dark architectural stone arch illuminated by glowing gold trim light and drifting golden dust motes. Regal dramatic shadows, timeless painterly luxury depth.",
            accentHex = "#F59E0B", secondaryHex = "#B45309", baseHex = "#0E0903",
            motif = TemplateMotif.GOLD_DUST, previewDrawable = R.drawable.img_tpl_royal_luxury_1798636917637,
            popular = true, newlyAdded = true
        ),
        EditingTemplate(
            id = "minimal_aesthetic",
            number = 37,
            name = "Minimal Aesthetic",
            subtitle = "Soft slate air & pure focus",
            category = TemplateCategory.PORTRAIT,
            prompt = "Refine into a calm minimalist modern portrait. Soft diffused cool daylight, clean deep slate-navy negative space, balanced subtle highlights, uncluttered contemporary design feel.",
            accentHex = "#93C5FD", secondaryHex = "#475569", baseHex = "#0B1120",
            motif = TemplateMotif.VIGNETTE
        ),
        EditingTemplate(
            id = "metallic_poster",
            number = 38,
            name = "Metallic Poster",
            subtitle = "Brushed steel & specular sheen",
            category = TemplateCategory.EFFECTS,
            prompt = "Grade into a sleek liquid-metal poster aesthetic. Cool brushed titanium backdrop, sharp mirror-like blue-white rim highlights tracing contours, industrial futuristic precision.",
            accentHex = "#E2E8F0", secondaryHex = "#38BDF8", baseHex = "#080D16",
            motif = TemplateMotif.CHROME
        ),
        EditingTemplate(
            id = "fantasy_world",
            number = 39,
            name = "Fantasy World",
            subtitle = "Mystic glowing forest & fireflies",
            category = TemplateCategory.ANIME,
            prompt = "Transport the subject into an enchanted twilight fantasy realm with bioluminescent cyan flora, drifting violet fireflies, volumetric moonbeams, cinematic fairytale realism.",
            accentHex = "#A855F7", secondaryHex = "#2DD4BF", baseHex = "#070E1F",
            motif = TemplateMotif.AURORA, newlyAdded = true
        ),
        EditingTemplate(
            id = "scifi_portrait",
            number = 40,
            name = "Sci-Fi Portrait",
            subtitle = "Starship corridor & HUD glow",
            category = TemplateCategory.SCI_FI,
            prompt = "Set inside a sleek dark starship observation deck lit by subtle cyan and blue strip lights curving into deep perspective. Crisp theatrical portrait framing, high-tech minimalist vibe.",
            accentHex = "#22D3EE", secondaryHex = "#3B82F6", baseHex = "#040B1C",
            motif = TemplateMotif.ORBIT, previewDrawable = R.drawable.img_tpl_space_astronaut_1798636918138
        ),
        EditingTemplate(
            id = "street_photography",
            number = 41,
            name = "Street Photography",
            subtitle = "Candid dusk bokeh & urban grit",
            category = TemplateCategory.RETRO,
            prompt = "Re-compose as candid 50mm night street photography. Authentic urban city depth, soft glowing storefront bokeh, natural micro-grain, rich blue-hour shadows and crisp skin tone.",
            accentHex = "#60A5FA", secondaryHex = "#F59E0B", baseHex = "#070C17",
            motif = TemplateMotif.RAINDROPS
        ),
        EditingTemplate(
            id = "moody_portrait",
            number = 42,
            name = "Moody Portrait",
            subtitle = "Deep teal shadows & quiet drama",
            category = TemplateCategory.CINEMATIC,
            prompt = "Craft a poetic moody low-key portrait. Deep teal-navy shadows, gentle soft directional light highlighting half the face, intimate atmospheric stillness, cinema still clarity.",
            accentHex = "#14B8A6", secondaryHex = "#3B82F6", baseHex = "#041117",
            motif = TemplateMotif.VIGNETTE
        ),
        EditingTemplate(
            id = "film_grain",
            number = 43,
            name = "Film Grain",
            subtitle = "Organic 16mm texture & glow",
            category = TemplateCategory.RETRO,
            prompt = "Render with authentic tactile 16mm cinema film grain, soft diffused highlight bloom, slightly lifted midnight navy blacks, nostalgic indie film photography texture.",
            accentHex = "#A78BFA", secondaryHex = "#FBBF24", baseHex = "#0E0B14",
            motif = TemplateMotif.SCANLINES
        ),
        EditingTemplate(
            id = "manga_style",
            number = 44,
            name = "Manga Style",
            subtitle = "Crisp ink linework & screentones",
            category = TemplateCategory.ANIME,
            prompt = "Convert into a striking high-contrast Japanese manga ink illustration. Crisp bold brush linework, dramatic screentone shading, speed-line radial energy accent, clean monochrome with subtle electric blue highlight.",
            accentHex = "#E2E8F0", secondaryHex = "#3B82F6", baseHex = "#080A12",
            motif = TemplateMotif.COMIC_DOTS
        ),
        EditingTemplate(
            id = "comic_book",
            number = 45,
            name = "Comic Book",
            subtitle = "Halftone pop-art hero ink",
            category = TemplateCategory.ANIME,
            prompt = "Transform into a bold modern graphic novel comic-book cover illustration. Crisp dynamic ink outlines, subtle halftone dot texture, vibrant cyan and magenta split shadows, dramatic energy backdrop.",
            accentHex = "#EC4899", secondaryHex = "#22D3EE", baseHex = "#0D0720",
            motif = TemplateMotif.COMIC_DOTS
        ),
        EditingTemplate(
            id = "chrome_effect",
            number = 46,
            name = "Chrome Effect",
            subtitle = "Liquid silver & holographic sheen",
            category = TemplateCategory.EFFECTS,
            prompt = "Surround the subject with sculpted liquid chrome waves and iridescent holographic blue-violet reflections inside a futuristic minimalist mirror studio. Keep the face natural and crisp.",
            accentHex = "#94A3B8", secondaryHex = "#22D3EE", baseHex = "#080D1B",
            motif = TemplateMotif.CHROME, newlyAdded = true
        ),
        EditingTemplate(
            id = "digital_art",
            number = 47,
            name = "Digital Art",
            subtitle = "Painterly concept-art brush glow",
            category = TemplateCategory.ANIME,
            prompt = "Paint as luminous contemporary digital concept art preserving exact facial likeness. Expressive impasto brushstrokes across clothing and glowing cyan-violet background clouds, dramatic studio polish.",
            accentHex = "#818CF8", secondaryHex = "#22D3EE", baseHex = "#0A0C22",
            motif = TemplateMotif.PRISM
        ),
        EditingTemplate(
            id = "3d_avatar",
            number = 48,
            name = "3D Avatar",
            subtitle = "Stylized next-gen CGI render",
            category = TemplateCategory.SCI_FI,
            prompt = "Render as a polished high-end stylized 3D CGI character portrait inspired by modern animated feature films while keeping recognizable facial features. Soft subsurface skin lighting, vivid studio rim lights.",
            accentHex = "#38BDF8", secondaryHex = "#A855F7", baseHex = "#081024",
            motif = TemplateMotif.ORBIT, popular = true, newlyAdded = true
        ),
        EditingTemplate(
            id = "ultra_hd_portrait",
            number = 49,
            name = "Ultra HD Portrait",
            subtitle = "Razor clarity & true-to-life light",
            category = TemplateCategory.PORTRAIT,
            prompt = "Enhance this portrait to extraordinary Ultra-HD studio quality. Clean noise reduction, crisp natural eye catchlights, refined balanced dynamic range, authentic skin detail, subtle soft dark studio separation.",
            accentHex = "#22D3EE", secondaryHex = "#3B82F6", baseHex = "#060D1E",
            motif = TemplateMotif.HALO, popular = true
        ),
        EditingTemplate(
            id = "custom_ai_style",
            number = 50,
            name = "Custom AI Style",
            subtitle = "Write your own creative vision",
            category = TemplateCategory.CUSTOM,
            prompt = "Follow the user's custom creative prompt carefully while preserving natural facial identity, crisp lighting coherence, realistic shadows, and magazine-grade photographic polish.",
            accentHex = "#22D3EE", secondaryHex = "#A855F7", baseHex = "#09081E",
            motif = TemplateMotif.PRISM, trending = true, newlyAdded = true
        )
    )

    val categories: List<TemplateCategory> = TemplateCategory.entries

    fun findById(id: String): EditingTemplate =
        allTemplates.firstOrNull { it.id == id } ?: allTemplates.first()

    fun popularTemplates(): List<EditingTemplate> = allTemplates.filter { it.popular }
    fun trendingTemplates(): List<EditingTemplate> = allTemplates.filter { it.trending }
    fun newTemplates(): List<EditingTemplate> = allTemplates.filter { it.newlyAdded }
}
