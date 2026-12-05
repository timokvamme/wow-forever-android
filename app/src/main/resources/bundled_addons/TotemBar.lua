-- TotemBar: keeps Blizzard's Totem Bar (Call of the Elements) on screen with the Gamepad UI.
-- Blizzard hides it whenever the normal action bars are replaced, which the Gamepad UI does.
-- It only shows the bar again (out of combat); it doesn't change the bar or what it casts.

local addonName = ...
local db

-- Options shown in Options > AddOns > Totem Bar (and /ftotem).
local OPTIONS = {
  { key = "keepShown", label = "Show the Totem Bar with the Gamepad UI", default = true },
}

---------------------------------------------------------------------------------------------------

local bar = _G.MultiCastActionBarFrame

local function hasTotemBar()
  return bar and (bar.numActiveSlots or 0) > 0
end

local function refresh()
  if not db or not db.keepShown or not hasTotemBar() then return end
  if InCombatLockdown() or bar:IsShown() then return end
  bar:Show()
end

local events = CreateFrame("Frame")
events:RegisterEvent("ADDON_LOADED")
events:RegisterEvent("PLAYER_ENTERING_WORLD")
events:RegisterEvent("PLAYER_REGEN_ENABLED")
events:RegisterEvent("UPDATE_MULTI_CAST_ACTIONBAR")
events:RegisterEvent("SPELLS_CHANGED")
events:SetScript("OnEvent", function(_, event, name)
  if event == "ADDON_LOADED" then
    if name ~= addonName then return end
    TotemBarDB = TotemBarDB or {}
    db = TotemBarDB
    ForeverTweaks.buildSettings("Totem Bar", "/ftotem", db, OPTIONS, function()
      if db.keepShown then refresh() elseif bar and not InCombatLockdown() and bar.UpdateShownState then
        bar:UpdateShownState()
      end
    end)
    return
  end
  C_Timer.After(0.5, refresh)
end)

if bar then
  if bar.UpdateShownState then hooksecurefunc(bar, "UpdateShownState", function() C_Timer.After(0, refresh) end) end
  bar:HookScript("OnHide", function() C_Timer.After(0, refresh) end)
end

-- /ftotemcheck prints why the bar is or isn't showing.
SLASH_FOREVERTOTEMCHECK1 = "/ftotemcheck"
SlashCmdList.FOREVERTOTEMCHECK = function()
  if not bar then
    print("Totem Bar: this client has no Totem Bar frame.")
    return
  end
  print(string.format("Totem Bar: totem slots=%d, shown=%s, hidden by action bar swap=%s, in combat=%s",
    bar.numActiveSlots or 0, tostring(bar:IsShown()), tostring(bar.inMainActionBarState == false),
    tostring(InCombatLockdown())))
end
