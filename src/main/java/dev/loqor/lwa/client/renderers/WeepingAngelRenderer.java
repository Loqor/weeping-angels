package dev.loqor.lwa.client.renderers;

import dev.loqor.lwa.client.models.AngelModel;
import dev.loqor.lwa.client.renderers.feature.AngeredEyesFeatureRenderer;
import dev.loqor.lwa.client.renderers.feature.AngeredMouthFeatureRenderer;
import dev.loqor.lwa.client.renderers.feature.DamageOverlayFeatureRenderer;
import dev.loqor.lwa.core.entities.WeepingAngelEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class WeepingAngelRenderer extends MobEntityRenderer<WeepingAngelEntity, AngelModel<WeepingAngelEntity>> {
    public WeepingAngelRenderer(EntityRendererFactory.Context context) {
        super(context, new AngelModel<>(AngelModel.getTexturedModelData().createModel()), 0.5f);
        this.addFeature(new DamageOverlayFeatureRenderer(this));
        this.addFeature(new AngeredEyesFeatureRenderer(this));
        this.addFeature(new AngeredMouthFeatureRenderer(this));
    }


    @Override
    public Identifier getTexture(WeepingAngelEntity entity) {
        return entity.getAngel().texture();
    }
}
