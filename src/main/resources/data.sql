DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'lending_desk_profiles' AND column_name = 'tag'
    ) THEN
        INSERT INTO lending_desk_profile_tags (profile_id, tag_order, tag)
        SELECT p.id, COALESCE((SELECT MAX(t.tag_order) + 1 FROM lending_desk_profile_tags t WHERE t.profile_id = p.id), 0), btrim(p.tag)
        FROM lending_desk_profiles p
        WHERE p.tag IS NOT NULL AND btrim(p.tag) <> ''
          AND NOT EXISTS (SELECT 1 FROM lending_desk_profile_tags t WHERE t.profile_id = p.id AND t.tag = btrim(p.tag));
        UPDATE lending_desk_profiles SET tag = NULL WHERE tag IS NOT NULL;
    END IF;
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'equipment_items' AND column_name = 'tag'
    ) THEN
        INSERT INTO equipment_item_tags (item_id, tag_order, tag)
        SELECT i.id, COALESCE((SELECT MAX(t.tag_order) + 1 FROM equipment_item_tags t WHERE t.item_id = i.id), 0), btrim(i.tag)
        FROM equipment_items i
        WHERE i.tag IS NOT NULL AND btrim(i.tag) <> ''
          AND NOT EXISTS (SELECT 1 FROM equipment_item_tags t WHERE t.item_id = i.id AND t.tag = btrim(i.tag));
        UPDATE equipment_items SET tag = NULL WHERE tag IS NOT NULL;
    END IF;
END $$@@
CREATE UNIQUE INDEX IF NOT EXISTS ux_lending_desk_profiles_email_lower
    ON lending_desk_profiles (lower(email))@@
