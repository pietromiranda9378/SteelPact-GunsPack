package dev.steelpact.tweaks;

import com.raiiiden.taczadditions.config.TacZAdditionsConfig;
import com.tacz.guns.config.client.KeyConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.common.ForgeConfigSpec;
import vn.taczdof.DofSettings;

import java.io.File;
import java.util.Locale;

public class TweaksConfigScreen extends Screen {
    private final Screen parent;
    private int activeTab = 0;
    private int additionsPage = 0;
    private int taczSoPage = 0;

    public TweaksConfigScreen(Screen parent) {
        super(Component.literal("Steel Pact Tacz/SBW Tweaks"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();

        int tabW = 84;
        int tabGap = 4;
        int totalTabW = tabW * 4 + tabGap * 3;
        int tabX = (this.width - totalTabW) / 2;
        int tabY = 24;

        addTabButton(tabX, tabY, tabW, "Geral / HUD", 0);
        addTabButton(tabX + tabW + tabGap, tabY, tabW, "TaCZ Overhaul", 1);
        addTabButton(tabX + (tabW + tabGap) * 2, tabY, tabW, "TaCZ Additions", 2);
        addTabButton(tabX + (tabW + tabGap) * 3, tabY, tabW, "TACZOP", 3);

        int btnWidth = 264;
        int btnHeight = 20;
        int centerX = (this.width - btnWidth) / 2;
        int startY = 52;
        int stepY = 22;

        if (activeTab == 0) {
            addToggle(centerX, startY, btnWidth, btnHeight, "TaCZ: Ocultar Crosshair", TweaksConfig.HIDE_TACZ_CROSSHAIR, TweaksConfig.SPEC,
                "§eOcultar Crosshair (TaCZ)§r\nEsconde a mira branca padrão no centro da tela ao segurar armas TaCZ.");
            addToggle(centerX, startY + stepY, btnWidth, btnHeight, "TaCZ: Ocultar Hitmarker", TweaksConfig.HIDE_TACZ_HITMARKER, TweaksConfig.SPEC,
                "§eOcultar Hitmarker (TaCZ)§r\nRemove o ícone de confirmação de acerto na tela ao atingir alvos.");
            addToggle(centerX, startY + stepY * 2, btnWidth, btnHeight, "TaCZ: Ocultar Killfeed", TweaksConfig.HIDE_TACZ_KILLFEED, TweaksConfig.SPEC,
                "§eOcultar Killfeed (TaCZ)§r\nEsconde o contador/aviso de abates exibido pelo TaCZ no canto da tela.");
            CycleButton<Boolean> crawlBtn = this.addRenderableWidget(
                CycleButton.onOffBuilder(KeyConfig.HOLD_TO_CRAWL.get())
                    .create(centerX, startY + stepY * 3, btnWidth, btnHeight, Component.literal("TaCZ: Segurar C p/ Deitar"), (btn, val) -> {
                        KeyConfig.HOLD_TO_CRAWL.set(val);
                        KeyConfig.HOLD_TO_CRAWL.save();
                    })
            );
            crawlBtn.setTooltip(Tooltip.create(Component.literal(
                "§eSegurar p/ Deitar (Prone)§r\nON: mantém deitado apenas enquanto segurar a tecla.\nOFF: aperta uma vez para deitar e outra para levantar.")));
            crawlBtn.setTooltipDelay(0);

            addToggle(centerX, startY + stepY * 4 + 6, btnWidth, btnHeight, "SBW: Ocultar Crosshair", TweaksConfig.HIDE_SBW_CROSSHAIR, TweaksConfig.SPEC,
                "§eOcultar Crosshair (SBW)§r\nEsconde a mira central arcade do SuperbWarfare fora de retículos de veículos.");
            addToggle(centerX, startY + stepY * 5 + 6, btnWidth, btnHeight, "SBW: Ocultar Hitmarker", TweaksConfig.HIDE_SBW_HITMARKER, TweaksConfig.SPEC,
                "§eOcultar Hitmarker (SBW)§r\nRemove a confirmação visual de impacto dos disparos dos veículos/lançadores do SBW.");
            addToggle(centerX, startY + stepY * 6 + 6, btnWidth, btnHeight, "SBW: Ocultar Killfeed", TweaksConfig.HIDE_SBW_KILLFEED, TweaksConfig.SPEC,
                "§eOcultar Killfeed (SBW)§r\nEsconde as mensagens de abate do SuperbWarfare no HUD.");
            addTaczSoPipToggle(centerX, startY + stepY * 7 + 6, btnWidth, btnHeight);
        } else if (activeTab == 1) {
            addToggle(centerX, startY, btnWidth, btnHeight, "Overhaul: First Person Body", TweaksConfig.ENABLE_FIRST_PERSON_BODY, TweaksConfig.SPEC,
                "§eCorpo em 1ª Pessoa§r\nMostra o tronco/pernas ao olhar para baixo em 1ª pessoa.\n§7Visual: recomendado OFF para evitar clipping com uniformes.");
            addToggle(centerX, startY + stepY, btnWidth, btnHeight, "Overhaul: Gun Durability", TweaksCommonConfig.ENABLE_GUN_DURABILITY, TweaksCommonConfig.SPEC,
                "§eDurabilidade e Travamento§r\nAtiva desgaste e falhas/panes mecânicas em armas TaCZ.");
            addToggle(centerX, startY + stepY * 2, btnWidth, btnHeight, "Overhaul: Stronger Recoil", TweaksCommonConfig.OVERHAUL_STRONGER_RECOIL, TweaksCommonConfig.SPEC,
                "§eRecuo Extra (Overhaul)§r\nAplica o multiplicador pesado de recuo do TaCZ Overhaul por cima do padrão.");
            addToggle(centerX, startY + stepY * 3, btnWidth, btnHeight, "Overhaul: Health System", TweaksCommonConfig.OVERHAUL_HEALTH_SYSTEM, TweaksCommonConfig.SPEC,
                "§eSistema de Saúde por Membros§r\nAtiva o sistema médico avançado estilo Tarkov (sangramento, fraturas e partes do corpo).");
            addToggle(centerX, startY + stepY * 4, btnWidth, btnHeight, "Overhaul: Stamina", TweaksCommonConfig.OVERHAUL_STAMINA, TweaksCommonConfig.SPEC,
                "§eSistema de Stamina§r\nAtiva barra de fôlego para corrida, pulos e sustentação da arma.");
            addToggle(centerX, startY + stepY * 5, btnWidth, btnHeight, "Overhaul: Magazine Retention", TweaksCommonConfig.OVERHAUL_MAGAZINE_RETENTION, TweaksCommonConfig.SPEC,
                "§eRetenção de Carregadores§r\nTrocar carregador parcial guarda o pente usado com as balas restantes no inventário.");
            addToggle(centerX, startY + stepY * 6, btnWidth, btnHeight, "Overhaul: Physical Item Drops", TweaksConfig.ENABLE_PHYSICAL_ITEM_DROPS, TweaksConfig.SPEC,
                "§eItens Físicos no Chão§r\nDesativa/ativa o efeito visual de itens e pentes caindo fisicamente no solo.");

            CycleButton<Boolean> pipBtn = this.addRenderableWidget(
                CycleButton.onOffBuilder(TweaksConfig.ENABLE_PIP_SCOPES.get())
                    .create(centerX, startY + stepY * 7, btnWidth, btnHeight, Component.literal("Overhaul: PiP Scopes"), (btn, val) -> {
                        TweaksConfig.ENABLE_PIP_SCOPES.set(val);
                        TweaksConfig.SPEC.save();
                        syncOverhaulPip(val);
                    })
            );
            pipBtn.setTooltip(Tooltip.create(Component.literal(
                "§eMiras Picture-in-Picture (PiP)§r\nRenderiza o zoom apenas dentro da lente da luneta.\n§7Visual: mais realista, porém mais pesado para FPS.")));
            pipBtn.setTooltipDelay(0);
        } else if (activeTab == 2) {
            initAdditionsTab();
        } else {
            initTaczSoTab();
        }

        int doneY = Math.min(this.height - 26, (activeTab >= 2 ? 216 : startY + stepY * 8 + 14));
        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(this.width / 2 - 100, doneY, 200, 20)
                .build()
        );
    }

    private void initAdditionsTab() {
        String[] subNames = {"Free Aim", "Kick/Física", "Hip/ADS", "Strafe/Recuo", "Inércia/Zoom"};
        int subW = 72;
        int subGap = 4;
        int subTotal = subNames.length * subW + (subNames.length - 1) * subGap;
        int subX = (this.width - subTotal) / 2;
        int subY = 48;
        for (int i = 0; i < subNames.length; i++) {
            final int idx = i;
            String label = (additionsPage == i) ? "[" + subNames[i] + "]" : subNames[i];
            Button sb = Button.builder(Component.literal(label), b -> {
                this.additionsPage = idx;
                this.init();
            }).bounds(subX + i * (subW + subGap), subY, subW, 18).build();
            sb.active = (additionsPage != i);
            this.addRenderableWidget(sb);
        }

        int colW = Math.min(182, (this.width - 28) / 2);
        int colGap = 10;
        int leftX = this.width / 2 - colW - colGap / 2;
        int rightX = this.width / 2 + colGap / 2;
        int y0 = 72;
        int rowH = 22;
        int h = 19;

        var c = TacZAdditionsConfig.CLIENT;
        var spec = TacZAdditionsConfig.CLIENT_SPEC;

        switch (additionsPage) {
            case 0 -> { // Free Aim (limites, deadzone, câmera, retorno)
                addToggle(leftX, y0, colW, h, "Free Aim Ativo", c.freeAimEnabled, spec,
                    "§eFree Aim Ativo§r\nSolta a arma do centro fixo da tela (estilo Insurgency / Squad / Unrecord).\n§aAfeta o tiro:§r o projétil segue o ângulo real do cano sincronizado com o servidor.");
                addToggle(rightX, y0, colW, h, "Free Aim no ADS", c.freeAimAffectAiming, spec,
                    "§eFree Aim no ADS§r\nOFF: ao mirar (botão direito), o Free Aim zera suavemente para o tiro cair exato no retículo.\nON: mantém o jogo livre mesmo dentro da mira/luneta.");

                addSlider(leftX, y0 + rowH, colW, h, "Limite Horiz.", "°", c.freeAimMaxYaw, 0.0, 60.0, 0.5, spec,
                    "§eLimite Horizontal (maxYaw)§r\nÂngulo máximo (em graus) que a arma pode girar para esquerda/direita.\n§7Visual: maior = o cano varre uma área mais larga da tela antes de travar na borda. §aAfeta o tiro.§r");
                addSlider(rightX, y0 + rowH, colW, h, "Limite Vert.", "°", c.freeAimMaxPitch, 0.0, 60.0, 0.5, spec,
                    "§eLimite Vertical (maxPitch)§r\nÂngulo máximo (em graus) que a arma pode subir/descer dentro da tela.\n§7Visual: maior = mais liberdade vertical antes de parar no limite. §aAfeta o tiro.§r");

                addSlider(leftX, y0 + rowH * 2, colW, h, "Deadzone H.", "°", c.freeAimDeadzoneYaw, 0.0, 45.0, 0.5, spec,
                    "§eDeadzone Horizontal§r\nMetade da largura da janela livre central (em graus) onde o mouse mexe a arma antes de empurrar a câmera.\n§7Visual: maior = mais espaço para apontar sem girar a cabeça. §aAfeta o tiro.§r");
                addSlider(rightX, y0 + rowH * 2, colW, h, "Deadzone V.", "°", c.freeAimDeadzonePitch, 0.0, 45.0, 0.5, spec,
                    "§eDeadzone Vertical§r\nMetade da altura da janela livre central (em graus) antes de a câmera começar a subir/descer junto.\n§7Visual: maior = mira mais solta verticalmente. §aAfeta o tiro.§r");

                addSlider(leftX, y0 + rowH * 3, colW, h, "Intensidade", "x", c.freeAimStrength, 0.0, 5.0, 0.05, spec,
                    "§eIntensidade Geral (strength)§r\nMultiplicador global aplicado a todos os ângulos do Free Aim.\n§7Visual: 0 = desligado; 1 = padrão; >1 = deslocamento e kick exagerados. §aAfeta o tiro.§r");
                addSlider(rightX, y0 + rowH * 3, colW, h, "Absorção Câm.", "", c.freeAimCameraAbsorb, 0.0, 1.0, 0.02, spec,
                    "§eAbsorção da Câmera§r\nQuanto do movimento do mouse move só a arma em vez de girar a câmera dentro da deadzone.\n§7Visual: 1.0 = câmera 100% parada até encostar na borda; 0.5 = câmera acompanha na metade da velocidade; 0.0 = câmera vanilla.§r");

                addSlider(leftX, y0 + rowH * 4, colW, h, "Atraso (Lag)", "", c.freeAimLag, 0.0, 1.0, 0.02, spec,
                    "§eAtraso da Arma (Lag)§r\nQuanto do giro da câmera a arma \"fica para trás\" ao virar rápido.\n§7Visual: 0.0 = acompanha firme onde apontou; 1.0 = viradas rápidas jogam o cano com força para o lado oposto. §aAfeta o tiro.§r");
                addSlider(rightX, y0 + rowH * 4, colW, h, "Suavização", "", c.freeAimSmoothing, 1.0, 60.0, 0.5, spec,
                    "§eSuavização (smoothing)§r\nQuão rápido o modelo 3D da arma alcança o ângulo alvo (por segundo).\n§7Visual: menor = mais pesado e flutuante; maior = resposta imediata e seca.§r");

                addSlider(leftX, y0 + rowH * 5, colW, h, "Ret. Deadzone", "", c.freeAimDeadzoneReturn, 0.0, 30.0, 0.25, spec,
                    "§eRetorno na Deadzone§r\nVelocidade com que a arma volta sozinha ao centro enquanto está dentro da deadzone.\n§7Visual: 0.0 = Free Aim puro (a arma fica exatamente onde você deixou); maior = puxa de volta ao centro rápido.§r");
                addSlider(rightX, y0 + rowH * 5, colW, h, "Ret. Borda", "", c.freeAimEdgeReturn, 0.0, 30.0, 0.25, spec,
                    "§eRetorno na Borda (Peso)§r\nVelocidade com que a arma é puxada de volta para dentro quando passa da deadzone.\n§7Visual: 2.0 = sensação pesada de body cam; 8.0+ = gruda rápido na borda ao girar.§r");
            }
            case 1 -> { // Kick / Física / Extras
                addSlider(leftX, y0, colW, h, "Roll Coupling", "", c.freeAimRollCoupling, -3.0, 3.0, 0.05, spec,
                    "§eInclinação Lateral (Roll Coupling)§r\nQuanto o deslocamento horizontal gira a arma em torno do próprio eixo (canting).\n§7Visual: só estético — positivo inclina para um lado ao mirar fora do centro, negativo inverte.§r");
                addSlider(rightX, y0, colW, h, "Max Roll", "°", c.freeAimMaxRoll, 0.0, 45.0, 0.5, spec,
                    "§eInclinação Máxima (maxRoll)§r\nLimite em graus da rotação lateral causada pelo Roll Coupling.\n§7Visual: só estético — maior permite a arma tombar mais de lado em grandes ângulos.§r");

                addSlider(leftX, y0 + rowH, colW, h, "Translate Vis.", "", c.freeAimTranslate, -0.05, 0.05, 0.002, spec,
                    "§eDeslizamento Visual (Translate)§r\nMove a arma lateral/verticalmente na tela conforme o Free Aim.\n§cAtenção: só cosmético!§r O tiro NÃO acompanha esse deslize. Deixe em §a0.000§r para alinhamento perfeito.");
                addSlider(rightX, y0 + rowH, colW, h, "Fire Kick", "°", c.freeAimFireKick, 0.0, 20.0, 0.1, spec,
                    "§eChute por Tiro (Fire Kick Dinâmico)§r\nEscala global (2.5 = 1x) aplicada sobre o recuo EFT/pose de cada arma!\n§7Hipfire (em pé ou deitado): mais alto. ADS: menor. Deitado + ADS: cai para ~1.0°. §aAfeta o tiro.§r");

                addSlider(leftX, y0 + rowH * 2, colW, h, "Kick Spread", "", c.freeAimFireKickSpread, 0.0, 2.0, 0.05, spec,
                    "§eEspalhamento Lateral do Kick§r\nFração do Fire Kick que desvia aleatoriamente para esquerda/direita a cada tiro.\n§7Visual: 0.0 = recuo sobe reto; 1.0+ = rajada balança bastante pros lados. §aAfeta o tiro.§r");
                addSlider(rightX, y0 + rowH * 2, colW, h, "Move Infl.", "", c.freeAimMoveInfluence, 0.0, 200.0, 1.0, spec,
                    "§eInfluência de Movimento§r\nQuanto arrancar, parar e andar de lado (strafe) empurra a arma dentro da deadzone.\n§7Visual: dá peso \"body cam\" aos passos. 0 = arma não sofre empurrão ao andar. §aAfeta o tiro.§r");

                addSlider(leftX, y0 + rowH * 3, colW, h, "Fall Infl.", "", c.freeAimFallInfluence, 0.0, 200.0, 1.0, spec,
                    "§eInfluência de Queda§r\nQuanto pular, cair e aterrissar joga o cano verticalmente.\n§7Visual: maior = impacto de pouso balança mais a arma pra baixo/cima. §aAfeta o tiro.§r");
                addToggle(rightX, y0 + rowH * 3, colW, h, "Laser Dot", c.enableLaserDot, spec,
                    "§ePonto do Laser§r\nRenderiza o ponto vermelho/verde real no mundo onde o acessório de laser está apontando.");

                addToggle(leftX, y0 + rowH * 4, colW, h, "Texto Munição", c.magazineText, spec,
                    "§eTexto de Munição Flutuante§r\nRecurso experimental que mostra a contagem de balas flutuando próximo ao carregador.");
                addToggle(rightX, y0 + rowH * 4, colW, h, "Cull Bolhas", c.cullBubbleTrailBehindWater, spec,
                    "§eOcultar Bolhas Fora d'Água§r\nON: rastros de bolhas de balas subaquáticas só aparecem se a câmera estiver dentro d'água.\nOFF: visíveis também da superfície.");
            }
            case 2 -> { // Hipfire / ADS
                addToggle(leftX, y0, colW, h, "Movimento Arma", c.enableGunMovement, spec,
                    "§eMovimento Cosmético da Arma§r\nAtiva o balanço/inércia extra ao mexer o mouse (sway e roll).\n§cSó visual!§r Desligar garante alinhamento 100% rígido entre o modelo da arma e a trajetória do tiro no Free Aim.");
                addToggle(rightX, y0, colW, h, "Movimento Strafe", c.enableStrafeMovement, spec,
                    "§eMovimento de Strafe§r\nAtiva inclinação e balanço da arma ao caminhar para os lados (A/D).\n§cSó visual!§r Não altera onde o tiro sai.");

                addSlider(leftX, y0 + rowH, colW, h, "Hip Yaw Mult", "x", c.hipfireYawMultiplier, -10.0, 10.0, 0.05, spec,
                    "§eBal. Horizontal no Hipfire§r\nMultiplica o balanço esquerdo/direito da arma ao girar a câmera sem mirar.\n§cSó visual:§r valores altos deixam o cano visualmente desalinhado do tiro durante giros rápidos.");
                addSlider(rightX, y0 + rowH, colW, h, "Hip Pitch Mult", "x", c.hipfirePitchMultiplier, -10.0, 10.0, 0.05, spec,
                    "§eBal. Vertical no Hipfire§r\nMultiplica o balanço para cima/baixo da arma ao olhar pra cima/baixo sem mirar.\n§cSó visual:§r 0 = sem atraso vertical ao virar a câmera.");

                addSlider(leftX, y0 + rowH * 2, colW, h, "Hip Roll", "x", c.hipfireRollFactor, -10.0, 10.0, 0.05, spec,
                    "§eRoll no Hipfire§r\nQuanto a arma tomba de lado ao virar a câmera sem mirar.\n§cSó visual:§r negativo inverte a direção da inclinação.");
                addSlider(rightX, y0 + rowH * 2, colW, h, "ADS Yaw Mult", "x", c.aimingYawMultiplier, -10.0, 10.0, 0.05, spec,
                    "§eBal. Horizontal no ADS§r\nMultiplica o balanço esquerdo/direito da arma enquanto está mirando.\n§cSó visual:§r maior = mira \"arrasta\" mais atrás da câmera ao virar.");

                addSlider(leftX, y0 + rowH * 3, colW, h, "Hip Max Yaw", "°", c.maxHipYaw, 0.0, 45.0, 0.5, spec,
                    "§eLimite Yaw no Hipfire§r\nÂngulo máximo (graus) que o balanço cosmético pode girar a arma pros lados sem mirar.\n§cSó visual:§r 0 = elimina deslocamento horizontal falso.");
                addSlider(rightX, y0 + rowH * 3, colW, h, "Hip Max Pitch", "°", c.maxHipPitch, 0.0, 45.0, 0.5, spec,
                    "§eLimite Pitch no Hipfire§r\nÂngulo máximo (graus) que o balanço cosmético pode subir/descer a arma sem mirar.\n§cSó visual:§r 0 = elimina deslocamento vertical falso.");

                addSlider(leftX, y0 + rowH * 4, colW, h, "ADS Roll", "x", c.aimingRollFactor, -10.0, 10.0, 0.05, spec,
                    "§eRoll no ADS§r\nQuanto a arma/luneta inclina lateralmente ao virar a câmera mirando.\n§cSó visual:§r negativo inverte o lado.");
                addSlider(rightX, y0 + rowH * 4, colW, h, "ADS Max Yaw", "°", c.maxAimYaw, 0.0, 45.0, 0.5, spec,
                    "§eLimite Yaw no ADS§r\nÂngulo máximo (graus) do balanço lateral da arma enquanto está mirando.\n§cSó visual:§r menor = mira mais firme ao acompanhar alvos móveis.");

                addSlider(leftX, y0 + rowH * 5, colW, h, "ADS Max Pitch", "°", c.maxAimPitch, 0.0, 45.0, 0.5, spec,
                    "§eLimite Pitch no ADS§r\nÂngulo máximo (graus) do balanço vertical da arma enquanto está mirando.\n§cSó visual:§r menor = mira mais travada no centro.");
            }
            case 3 -> { // Strafe / Recuo Visual
                addSlider(leftX, y0, colW, h, "Str. Hip Yaw", "", c.strafeYawMultiplier, -40.0, 40.0, 0.5, spec,
                    "§eYaw de Strafe (Hipfire)§r\nQuanto andar pros lados (A/D) gira o cano lateralmente sem mirar.\n§cSó visual:§r 0 = não desalinha o cano ao andar.");
                addSlider(rightX, y0, colW, h, "Str. Hip Roll", "", c.strafeRollMultiplier, -40.0, 40.0, 0.5, spec,
                    "§eRoll de Strafe (Hipfire)§r\nQuanto andar pros lados (A/D) inclina a arma de lado sem mirar.\n§cSó visual:§r dá sensação dinâmica de peso nos passos.");

                addSlider(leftX, y0 + rowH, colW, h, "Str. ADS Yaw", "", c.aimStrafeYawMultiplier, -40.0, 40.0, 0.5, spec,
                    "§eYaw de Strafe (ADS)§r\nQuanto andar pros lados (A/D) gira a arma lateralmente enquanto está mirando.\n§cSó visual:§r 0 mantém o retículo firme ao strafar.");
                addSlider(rightX, y0 + rowH, colW, h, "Str. ADS Roll", "", c.aimStrafeRollMultiplier, -40.0, 40.0, 0.5, spec,
                    "§eRoll de Strafe (ADS)§r\nQuanto andar pros lados (A/D) tomba a mira de lado enquanto está mirando.\n§cSó visual:§r maior = inclinação mais agressiva.");

                addSlider(leftX, y0 + rowH * 2, colW, h, "Max Str. Yaw", "°", c.maxStrafeYaw, 0.0, 20.0, 0.5, spec,
                    "§eLimite Yaw de Strafe§r\nÂngulo máximo (graus) que o strafe pode girar a arma pros lados.\n§cSó visual:§r limita valores extremos de Str. Yaw.");
                addSlider(rightX, y0 + rowH * 2, colW, h, "Max Str. Roll", "°", c.maxStrafeRoll, 0.0, 40.0, 0.5, spec,
                    "§eLimite Roll de Strafe§r\nÂngulo máximo (graus) de inclinação lateral ao andar pros lados.\n§cSó visual:§r evita que a arma vire demais na tela.");

                addSlider(leftX, y0 + rowH * 3, colW, h, "Str. Smooth", "", c.strafeSmoothing, 0.01, 1.0, 0.01, spec,
                    "§eSuavização do Strafe§r\nQuão rápido a inclinação de strafe responde ao apertar A/D.\n§7Visual: menor = transição suave/pesada; maior = inclina na hora.");
                addSlider(rightX, y0 + rowH * 3, colW, h, "Recoil Vis. X", "", c.recoilVisualX, -10.0, 10.0, 0.1, spec,
                    "§eRecuo Visual X (Lateral)§r\nMultiplica o tremor esquerdo/direito do modelo da arma ao atirar.\n§cSó visual:§r 0 = arma não chacoalha pros lados na mão.");

                addSlider(leftX, y0 + rowH * 4, colW, h, "Recoil Vis. Y", "", c.recoilVisualY, -10.0, 10.0, 0.1, spec,
                    "§eRecuo Visual Y (Vertical)§r\nMultiplica o pulo vertical do modelo da arma ao atirar.\n§cSó visual:§r negativo inverte a direção do coice.");
                addSlider(rightX, y0 + rowH * 4, colW, h, "Recoil Vis. Z", "", c.recoilVisualZ, -20.0, 20.0, 0.25, spec,
                    "§eRecuo Visual Z (Coice p/ Trás)§r\nMultiplica o empurrão da coronha para trás no ombro a cada tiro.\n§cSó visual:§r dá impacto forte de disparo sem alterar a mira.");

                addSlider(leftX, y0 + rowH * 5, colW, h, "Kick Angle", "°", c.recoilKickAngle, -45.0, 45.0, 0.5, spec,
                    "§eÂngulo do Coice (Kick Angle)§r\nInclina o cano pra cima (ou baixo se negativo) por 0,3s a cada disparo.\n§cAtenção: só visual!§r Se estiver alto, o cano parece mirar acima de onde o tiro saiu. Use §a0.0°§r para zero desvio visual.");
                addSlider(rightX, y0 + rowH * 5, colW, h, "Kick Pivot", "", c.recoilKickPivot, -2.0, 2.0, 0.05, spec,
                    "§ePivô do Coice (Kick Pivot)§r\nAjusta o ponto no eixo Z (frente/trás) em torno do qual o cano gira no Kick Angle.\n§cSó visual:§r altera a sensação entre empunhadura fixa ou pivô na coronha.");
            }
            default -> { // Inércia / Zoom Variável
                addSlider(leftX, y0, colW, h, "Drag Smooth", "", c.dragSmoothing, 0.0, 1.0, 0.02, spec,
                    "§eSuavização de Arrasto (Inércia)§r\nQuanto peso o balanço da arma sente ao começar a girar a câmera.\n§cSó visual:§r menor = sensação mais pesada e lenta; maior = reação rápida.");
                addSlider(rightX, y0, colW, h, "Decay Factor", "", c.decayFactor, 0.0, 1.0, 0.02, spec,
                    "§eDecaimento do Balanço§r\nQuão rápido o balanço cosmético freia depois que você para o mouse.\n§cSó visual:§r menor = para quase na hora; perto de 1.0 = continua balançando por mais tempo.");

                addSlider(leftX, y0 + rowH, colW, h, "Momentum", "", c.momentumFactor, 0.0, 1.0, 0.02, spec,
                    "§eMomento (Inércia)§r\nQuanto a velocidade acumulada empurra a arma até a posição final.\n§cSó visual:§r maior = efeito mais \"molengo\" e com overshoot ao frear o mouse.");
                addSlider(rightX, y0 + rowH, colW, h, "Roll Sens.", "", c.rollSensitivity, -10.0, 10.0, 0.1, spec,
                    "§eSensibilidade de Roll§r\nIntensidade geral da inclinação lateral da arma ao girar a câmera.\n§cSó visual:§r negativo inverte o lado para onde a arma tomba.");

                addSlider(leftX, y0 + rowH * 2, colW, h, "Max Tilt", "°", c.maxTiltAngle, 0.0, 180.0, 1.0, spec,
                    "§eInclinação Máxima (Tilt)§r\nTeto em graus da inclinação lateral do balanço cosmético da arma.\n§cSó visual:§r impede que a arma gire demais em flicks extremos.");
                addSlider(rightX, y0 + rowH * 2, colW, h, "Zoom Scroll", "", c.variableZoomScrollSensitivity, 0.01, 1.0, 0.01, spec,
                    "§eSensibilidade do Zoom Variável§r\nFração do zoom total da luneta alterada por cada \"clique\" da rodinha do mouse.\n§7Visual: 0.125 ≈ 8 cliques do mínimo ao máximo; maior = zoom mais brusco.");

                addToggle(leftX, y0 + rowH * 3, colW, h, "Inverter Zoom", c.variableZoomInvertScroll, spec,
                    "§eInverter Rodinha do Zoom§r\nOFF: rolar pra cima aproxima o zoom.\nON: rolar pra baixo aproxima o zoom.");
                addSlider(rightX, y0 + rowH * 3, colW, h, "Zoom Smooth", "", c.variableZoomSmoothingSpeed, 0.05, 1.0, 0.02, spec,
                    "§eSuavização do Zoom§r\nVelocidade com que a magnificação da luneta acompanha o scroll por tick.\n§7Visual: 1.0 = muda na hora (seco); menor = aproximação suave estilo roda real.");

                addSlider(leftX, y0 + rowH * 4, colW, h, "Detent Snap", "", c.variableZoomDetentSnapRange, 0.0, 0.5, 0.01, spec,
                    "§eEncaixe nos Níveis (Detent Snap)§r\nLargura da zona magnética ao redor de cada zoom oficial da luneta (ex: 1x, 4x, 6x).\n§7Visual: maior = mais fácil parar exatamente nos níveis marcados da mira.");
                addSlider(rightX, y0 + rowH * 4, colW, h, "Detent Break", "", c.variableZoomDetentBreakout, 0.0, 1.0, 0.02, spec,
                    "§eTrava dos Níveis (Detent Break)§r\nEsforço extra de scroll para sair de um zoom travado (ex: de 4x para 4.5x).\n§7Visual: 0.0 = zoom 100% contínuo sem travas nos níveis.");

                addToggle(leftX, y0 + rowH * 5, colW, h, "Hand Reach", c.variableZoomHandReach, spec,
                    "§eMão no Anel de Zoom§r\nQuando ON, a mão esquerda sobe até a luneta enquanto você gira a rodinha do zoom.\n§7Visual: animação cosmética de ajuste de magnificação.");
                Button squadBtn = Button.builder(Component.literal("Preset: Squad ICO"), b -> {
                    applySquadIcoPreset();
                    this.init();
                }).bounds(rightX, y0 + rowH * 5, colW, h).build();
                squadBtn.setTooltip(Tooltip.create(Component.literal(
                    "§ePreset Squad ICO§r\nAplica os valores calibrados estilo Squad (point-shooting firme, inércia moderada, sem deslize cosmético e base Fire Kick 2.5).\n§7Funciona imediatamente sem reiniciar.")));
                squadBtn.setTooltipDelay(0);
                this.addRenderableWidget(squadBtn);
            }
        }
    }

    private void addSlider(int x, int y, int w, int h, String label, String unit, ForgeConfigSpec.DoubleValue cfg,
                           double min, double max, double step, ForgeConfigSpec spec, String tooltipText) {
        double current = Mth.clamp(cfg.get(), min, max);
        double norm = (max <= min) ? 0.0 : (current - min) / (max - min);
        ConfigSlider slider = new ConfigSlider(x, y, w, h, label, unit, cfg, min, max, step, spec, norm);
        if (tooltipText != null && !tooltipText.isEmpty()) {
            slider.setTooltip(Tooltip.create(Component.literal(tooltipText)));
            slider.setTooltipDelay(0);
        }
        this.addRenderableWidget(slider);
    }

    private static final class ConfigSlider extends AbstractSliderButton {
        private final String label;
        private final String unit;
        private final ForgeConfigSpec.DoubleValue cfg;
        private final double min;
        private final double max;
        private final double step;
        private final ForgeConfigSpec spec;

        ConfigSlider(int x, int y, int w, int h, String label, String unit, ForgeConfigSpec.DoubleValue cfg,
                     double min, double max, double step, ForgeConfigSpec spec, double initialNorm) {
            super(x, y, w, h, Component.empty(), Mth.clamp(initialNorm, 0.0, 1.0));
            this.label = label;
            this.unit = unit;
            this.cfg = cfg;
            this.min = min;
            this.max = max;
            this.step = step;
            this.spec = spec;
            updateMessage();
        }

        private double snappedValue() {
            double raw = min + this.value * (max - min);
            if (step > 0.0) {
                raw = Math.round(raw / step) * step;
            }
            return Mth.clamp(raw, min, max);
        }

        @Override
        protected void updateMessage() {
            double v = snappedValue();
            String fmt;
            if (step < 0.01) fmt = String.format(Locale.ROOT, "%.3f", v);
            else if (step < 0.1) fmt = String.format(Locale.ROOT, "%.2f", v);
            else fmt = String.format(Locale.ROOT, "%.1f", v);
            this.setMessage(Component.literal(label + ": " + fmt + unit));
        }

        @Override
        protected void applyValue() {
            cfg.set(snappedValue());
            spec.save();
        }
    }

    private void addTabButton(int x, int y, int w, String label, int tabIndex) {
        String text = (this.activeTab == tabIndex) ? "> " + label + " <" : label;
        Button btn = Button.builder(Component.literal(text), b -> {
            this.activeTab = tabIndex;
            this.init();
        }).bounds(x, y, w, 20).build();
        btn.active = (this.activeTab != tabIndex);
        this.addRenderableWidget(btn);
    }

    private static void syncOverhaulPip(boolean enabled) {
        try {
            File cfgDir = net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().toFile();
            DofSettings s = DofSettings.get(cfgDir);
            s.fakePipEnabled = enabled;
            s.saveNow(cfgDir);
        } catch (Throwable ignored) {
        }
    }

    private void addTaczSoPipToggle(int x, int y, int w, int h) {
        Boolean current = readTaczSoPipEnabled();
        if (current == null) {
            Button disabled = Button.builder(Component.literal("TACZOP: PiP Scopes (N/A)"), b -> {})
                .bounds(x, y, w, h).build();
            disabled.active = false;
            disabled.setTooltip(Tooltip.create(Component.literal(
                "§eTACZOP (TaCZ: Scopes Overhaul)§r\nMod taczso não encontrado na pasta mods.")));
            disabled.setTooltipDelay(0);
            this.addRenderableWidget(disabled);
            return;
        }
        CycleButton<Boolean> btn = this.addRenderableWidget(
            CycleButton.onOffBuilder(current)
                .create(x, y, w, h, Component.literal("TACZOP: PiP Scopes"), (b, val) -> setTaczSoPipEnabled(val))
        );
        btn.setTooltip(Tooltip.create(Component.literal(
            "§eTACZOP: PiP Scopes (taczso)§r\nON: modo INLINE (magnificação real dentro da lente, compatível com Embeddium/shaders).\nOFF: modo OFF (zoom na tela inteira do TaCZ padrão, maior FPS).\n§7Aplica na hora sem reiniciar.")));
        btn.setTooltipDelay(0);
    }

    private static Boolean readTaczSoPipEnabled() {
        try {
            Class<?> cfgCls = Class.forName("com.raiiiden.taczso.config.TaczSoConfig");
            Object client = cfgCls.getField("CLIENT").get(null);
            Object modeVal = client.getClass().getField("mode").get(client);
            Object mode = modeVal.getClass().getMethod("get").invoke(modeVal);
            return mode != null && !"OFF".equals(mode.toString());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void setTaczSoPipEnabled(boolean enabled) {
        try {
            Class<?> cfgCls = Class.forName("com.raiiiden.taczso.config.TaczSoConfig");
            Class<?> modeEnum = Class.forName("com.raiiiden.taczso.PipScopeMode");
            Object client = cfgCls.getField("CLIENT").get(null);
            Object modeVal = client.getClass().getField("mode").get(client);
            Object target = Enum.valueOf((Class<Enum>) modeEnum, enabled ? "INLINE" : "OFF");
            modeVal.getClass().getMethod("set", Object.class).invoke(modeVal, target);
            Object spec = cfgCls.getField("CLIENT_SPEC").get(null);
            spec.getClass().getMethod("save").invoke(spec);
        } catch (Throwable ignored) {
        }
    }

    private static void applySquadIcoPreset() {
        var c = TacZAdditionsConfig.CLIENT;
        c.freeAimEnabled.set(true);
        c.freeAimAffectAiming.set(true);
        c.freeAimStrength.set(1.0);
        c.freeAimCameraAbsorb.set(0.22);
        c.freeAimLag.set(0.30);
        c.freeAimDeadzoneYaw.set(3.5);
        c.freeAimDeadzonePitch.set(2.5);
        c.freeAimMaxYaw.set(14.0);
        c.freeAimMaxPitch.set(12.0);
        c.freeAimDeadzoneReturn.set(1.8);
        c.freeAimEdgeReturn.set(5.5);
        c.freeAimSmoothing.set(16.0);
        c.freeAimRollCoupling.set(0.15);
        c.freeAimMaxRoll.set(8.0);
        c.freeAimTranslate.set(0.0);
        c.freeAimFireKick.set(2.5);
        c.freeAimFireKickSpread.set(0.8);
        c.freeAimMoveInfluence.set(28.0);
        c.freeAimFallInfluence.set(22.0);
        c.enableGunMovement.set(true);
        c.enableStrafeMovement.set(true);
        c.dragSmoothing.set(0.14);
        c.decayFactor.set(0.62);
        c.momentumFactor.set(0.32);
        c.rollSensitivity.set(0.9);
        c.maxTiltAngle.set(14.0);
        c.hipfireYawMultiplier.set(0.85);
        c.hipfirePitchMultiplier.set(0.80);
        c.hipfireRollFactor.set(1.25);
        c.maxHipYaw.set(7.0);
        c.maxHipPitch.set(4.0);
        c.aimingYawMultiplier.set(0.45);
        c.aimingRollFactor.set(1.40);
        c.maxAimYaw.set(4.5);
        c.maxAimPitch.set(2.0);
        c.strafeRollMultiplier.set(10.0);
        c.aimStrafeRollMultiplier.set(7.5);
        c.maxStrafeRoll.set(10.0);
        c.strafeSmoothing.set(0.18);
        c.recoilVisualX.set(0.0);
        c.recoilVisualY.set(0.0);
        c.recoilVisualZ.set(2.0);
        c.recoilKickAngle.set(0.0);
        c.recoilKickPivot.set(0.0);
        TacZAdditionsConfig.CLIENT_SPEC.save();
    }

    private void initTaczSoTab() {
        Object clientCfg;
        Object clientSpec;
        try {
            Class<?> cfgCls = Class.forName("com.raiiiden.taczso.config.TaczSoConfig");
            clientCfg = cfgCls.getField("CLIENT").get(null);
            clientSpec = cfgCls.getField("CLIENT_SPEC").get(null);
        } catch (Throwable ignored) {
            Button missing = Button.builder(Component.literal("TACZOP (taczso) não está instalado"), b -> {})
                .bounds(this.width / 2 - 120, 96, 240, 20).build();
            missing.active = false;
            this.addRenderableWidget(missing);
            return;
        }

        String[] subNames = {"PiP / Blur", "Vidro / Lente", "Retículo"};
        int subW = 92;
        int subGap = 6;
        int subTotal = subNames.length * subW + (subNames.length - 1) * subGap;
        int subX = (this.width - subTotal) / 2;
        int subY = 48;
        for (int i = 0; i < subNames.length; i++) {
            final int idx = i;
            String label = (taczSoPage == i) ? "[" + subNames[i] + "]" : subNames[i];
            Button sb = Button.builder(Component.literal(label), b -> {
                this.taczSoPage = idx;
                this.init();
            }).bounds(subX + i * (subW + subGap), subY, subW, 18).build();
            sb.active = (taczSoPage != i);
            this.addRenderableWidget(sb);
        }

        int colW = Math.min(182, (this.width - 28) / 2);
        int colGap = 10;
        int leftX = this.width / 2 - colW - colGap / 2;
        int rightX = this.width / 2 + colGap / 2;
        int y0 = 72;
        int rowH = 22;
        int h = 19;

        if (taczSoPage == 0) {
            addReflectTaczSoMode(leftX, y0, colW, h, clientCfg, clientSpec);
            addReflectToggle(rightX, y0, colW, h, "World Blur Ativo", clientCfg, "worldBlurEnabled", clientSpec,
                "§eDesfoque Fora da Mira§r\nDesfoca o cenário fora da luneta/red-dot ao mirar (foco do olho).");

            addReflectSlider(leftX, y0 + rowH, colW, h, "Gun Pullback", "", clientCfg, "gunPullback", 0.0, 0.9, 0.01, clientSpec,
                "§eAproximação da Ocular (Pullback)§r\nPuxa a luneta em direção ao olho até preencher essa fração da tela.\n§cAtenção:§r valores altos (>0.25) fazem miras russas (1P78/1P76) entrarem na câmera ao atirar! Recomendado §a0.15–0.20§r.");
            addReflectSlider(rightX, y0 + rowH, colW, h, "Min Mag PiP", "x", clientCfg, "realMinMagnification", 1.0, 50.0, 0.5, clientSpec,
                "§eMagnificação Mínima PiP Real§r\nAbaixo desse zoom usa recorte leve; 1.0x sempre usa magnificação real.");

            addReflectSlider(leftX, y0 + rowH * 2, colW, h, "Blur Lunetas", "", clientCfg, "worldBlur", 0.0, 1.0, 0.05, clientSpec,
                "§eBlur Fora de Lunetas§r\nIntensidade do desfoque do mundo ao redor de lunetas com zoom (0 = desligado).");
            addReflectSlider(rightX, y0 + rowH * 2, colW, h, "Blur Red-Dot", "", clientCfg, "worldBlurSights", 0.0, 1.0, 0.05, clientSpec,
                "§eBlur Fora de Red-Dot/Holo§r\nIntensidade do desfoque do cenário ao redor de miras 1x (0 = desligado).");

            addReflectSlider(leftX, y0 + rowH * 3, colW, h, "Raio do Blur", "px", clientCfg, "worldBlurRadius", 0.5, 24.0, 0.5, clientSpec,
                "§eRaio do Desfoque§r\nTamanho do borrão em pixels (referência 1080p). Maior = mais suave/intenso.");
            addReflectSlider(rightX, y0 + rowH * 3, colW, h, "Escala REAL", "x", clientCfg, "realResolutionScale", 0.25, 2.0, 0.05, clientSpec,
                "§eEscala Resolução (modo REAL)§r\nSó usado no modo legado REAL. Abaixo de 1.0 deixa a lente borrada mas ganha FPS.");

            addReflectToggle(leftX, y0 + rowH * 4, colW, h, "REAL Todo Frame", clientCfg, "realRefreshEveryFrame", clientSpec,
                "§eAtualizar Todo Frame (REAL)§r\nSó modo legado REAL. OFF reaproveita o frame anterior parado para ganhar FPS.");
            addReflectToggle(rightX, y0 + rowH * 4, colW, h, "FAKE Suave", clientCfg, "fakeSmoothSampling", clientSpec,
                "§eFiltragem Suave (FAKE)§r\nSó modo legado FAKE. ON suaviza pixels na lente; OFF mantém pixelado.");

            addReflectToggle(leftX, y0 + rowH * 5, colW, h, "FAKE Ocultar Tubo", clientCfg, "fakeHideScopeInterior", clientSpec,
                "§eOcultar Interior do Tubo (FAKE)§r\nSó modo legado FAKE com shaders. Aumenta o zoom mínimo para esconder o tubo.");
        } else if (taczSoPage == 1) {
            addReflectToggle(leftX, y0, colW, h, "Efeito de Vidro", clientCfg, "glassEnabled", clientSpec,
                "§eVidro Óptico Revestido§r\nAtiva cor da lente, vinheta, sombra do eyebox, reflexos, distorção e sujeira.\n§7OFF também desliga os efeitos do retículo.§r");
            addReflectSlider(rightX, y0, colW, h, "Força Tint", "", clientCfg, "glassTintStrength", 0.0, 4.0, 0.05, clientSpec,
                "§eIntensidade da Cor da Lente§r\nQuanto a lente altera a tonalidade da imagem (0 = neutro).");

            addReflectSlider(leftX, y0 + rowH, colW, h, "Borda Escura", "", clientCfg, "glassEdgeDarkening", 0.0, 4.0, 0.05, clientSpec,
                "§eEscurecimento nas Bordas§r\nPerda de luz nas bordas da lente curva. Maior = vinheta óptica mais forte.");
            addReflectSlider(rightX, y0 + rowH, colW, h, "Scope Shadow", "", clientCfg, "glassScopeShadow", 0.0, 1.0, 0.05, clientSpec,
                "§eSombra do Eyebox (Crescente)§r\nSombra preta que aparece na luneta quando o olho sai do eixo ao mexer/atirar.\n§7Visual: 1.0 = escurece totalmente; 0.0 = desliga.§r");

            addReflectSlider(leftX, y0 + rowH * 2, colW, h, "Reflexos", "", clientCfg, "glassReflectionStrength", 0.0, 4.0, 0.05, clientSpec,
                "§eReflexos do Revestimento§r\nBrilhos, sheen colorido e fantasmas de luz forte no vidro da lente.");
            addReflectSlider(rightX, y0 + rowH * 2, colW, h, "Distorção Vidro", "", clientCfg, "glassDistortionStrength", 0.0, 4.0, 0.05, clientSpec,
                "§eDistorção de Borda§r\nEsticamento e blur perto do aro da lente (o centro nunca distorce).");

            addReflectSlider(leftX, y0 + rowH * 3, colW, h, "Aberr. Cromát.", "", clientCfg, "glassChromaticAberration", 0.0, 4.0, 0.05, clientSpec,
                "§eAberração Cromática do Vidro§r\nFranjas vermelhas/azuis nas extremidades da lente óptica.");
            addReflectSlider(rightX, y0 + rowH * 3, colW, h, "Sujeira/Poeira", "", clientCfg, "glassImperfectionStrength", 0.0, 4.0, 0.05, clientSpec,
                "§eImperfeições do Vidro§r\nPoeira, manchas e marcas de dedo sutis fora de foco na lente.");
        } else {
            addReflectToggle(leftX, y0, colW, h, "Efeitos Retículo", clientCfg, "reticleEnabled", clientSpec,
                "§eEfeitos no Retículo§r\nAtiva brilho, desfoque, fantasma e paralaxe óptica atrás do vidro.");
            addReflectSlider(rightX, y0, colW, h, "Brilho (Glow)", "", clientCfg, "reticleGlow", 0.0, 4.0, 0.05, clientSpec,
                "§eBrilho do Retículo§r\nHalo suave em miras iluminadas (mais forte no escuro, lavado sob céu claro).");

            addReflectSlider(leftX, y0 + rowH, colW, h, "Blur Retículo", "", clientCfg, "reticleBlur", 0.0, 4.0, 0.05, clientSpec,
                "§eDesfoque do Retículo§r\nSuaviza o retículo quando o olho sai do eixo ou perto das bordas da lente.");
            addReflectSlider(rightX, y0 + rowH, colW, h, "Ghost Retículo", "", clientCfg, "reticleGhost", 0.0, 4.0, 0.05, clientSpec,
                "§eImagem Fantasma§r\nSegunda cópia fraca do retículo refletindo entre os elementos internos da lente.");

            addReflectSlider(leftX, y0 + rowH * 2, colW, h, "Paralaxe", "", clientCfg, "reticleParallax", 0.0, 4.0, 0.05, clientSpec,
                "§eParalaxe Óptica§r\nQuanto o retículo desloca quando o olho sai do eixo da mira. Centralizado fica exato.");
            addReflectSlider(rightX, y0 + rowH * 2, colW, h, "Distorção Ret.", "", clientCfg, "reticleDistortion", 0.0, 4.0, 0.05, clientSpec,
                "§eDistorção do Retículo§r\nCurvatura das extremidades do retículo perto do aro da ocular.");

            addReflectSlider(leftX, y0 + rowH * 3, colW, h, "Aberr. Retíc.", "", clientCfg, "reticleChromaticAberration", 0.0, 4.0, 0.05, clientSpec,
                "§eAberração Cromática do Retículo§r\nFranjas vermelhas/azuis nas linhas do retículo fora do eixo.");
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void addReflectTaczSoMode(int x, int y, int w, int h, Object clientCfg, Object clientSpec) {
        try {
            Class<?> modeEnum = Class.forName("com.raiiiden.taczso.PipScopeMode");
            Object modeVal = clientCfg.getClass().getField("mode").get(clientCfg);
            Object current = modeVal.getClass().getMethod("get").invoke(modeVal);
            String curName = current != null ? current.toString() : "INLINE";
            Button btn = Button.builder(Component.literal("Modo PiP: " + curName), b -> {
                try {
                    String[] order = {"OFF", "INLINE", "FAKE", "REAL"};
                    Object now = modeVal.getClass().getMethod("get").invoke(modeVal);
                    String n = now != null ? now.toString() : "INLINE";
                    int idx = 0;
                    for (int i = 0; i < order.length; i++) {
                        if (order[i].equals(n)) { idx = i; break; }
                    }
                    String next = order[(idx + 1) % order.length];
                    Object nextEnum = Enum.valueOf((Class<Enum>) modeEnum, next);
                    modeVal.getClass().getMethod("set", Object.class).invoke(modeVal, nextEnum);
                    clientSpec.getClass().getMethod("save").invoke(clientSpec);
                    b.setMessage(Component.literal("Modo PiP: " + next));
                } catch (Throwable ignored) {
                }
            }).bounds(x, y, w, h).build();
            btn.setTooltip(Tooltip.create(Component.literal(
                "§eModo de Renderização PiP§r\nOFF: zoom tela inteira (TaCZ padrão).\nINLINE: recomendado! Magnificação real em 1 passe (Embeddium/shaders/Voxy).\nFAKE/REAL: modos legados.")));
            btn.setTooltipDelay(0);
            this.addRenderableWidget(btn);
        } catch (Throwable ignored) {
        }
    }

    private void addReflectToggle(int x, int y, int w, int h, String label, Object cfgObj, String fieldName,
                                  Object specObj, String tooltipText) {
        try {
            ForgeConfigSpec.BooleanValue val = (ForgeConfigSpec.BooleanValue) cfgObj.getClass().getField(fieldName).get(cfgObj);
            CycleButton<Boolean> btn = this.addRenderableWidget(
                CycleButton.onOffBuilder(val.get())
                    .create(x, y, w, h, Component.literal(label), (b, v) -> {
                        val.set(v);
                        try { specObj.getClass().getMethod("save").invoke(specObj); } catch (Throwable ignored) {}
                    })
            );
            btn.setTooltip(Tooltip.create(Component.literal(tooltipText)));
            btn.setTooltipDelay(0);
        } catch (Throwable ignored) {
        }
    }

    private void addReflectSlider(int x, int y, int w, int h, String label, String unit, Object cfgObj,
                                  String fieldName, double min, double max, double step, Object specObj, String tooltipText) {
        try {
            ForgeConfigSpec.DoubleValue val = (ForgeConfigSpec.DoubleValue) cfgObj.getClass().getField(fieldName).get(cfgObj);
            double current = Mth.clamp(val.get(), min, max);
            double norm = (max <= min) ? 0.0 : (current - min) / (max - min);
            ReflectDoubleSlider slider = new ReflectDoubleSlider(x, y, w, h, label, unit, val, min, max, step, specObj, norm);
            slider.setTooltip(Tooltip.create(Component.literal(tooltipText)));
            slider.setTooltipDelay(0);
            this.addRenderableWidget(slider);
        } catch (Throwable ignored) {
        }
    }

    private static final class ReflectDoubleSlider extends AbstractSliderButton {
        private final String label;
        private final String unit;
        private final ForgeConfigSpec.DoubleValue cfg;
        private final double min;
        private final double max;
        private final double step;
        private final Object spec;

        ReflectDoubleSlider(int x, int y, int w, int h, String label, String unit, ForgeConfigSpec.DoubleValue cfg,
                            double min, double max, double step, Object spec, double initialNorm) {
            super(x, y, w, h, Component.empty(), Mth.clamp(initialNorm, 0.0, 1.0));
            this.label = label;
            this.unit = unit;
            this.cfg = cfg;
            this.min = min;
            this.max = max;
            this.step = step;
            this.spec = spec;
            updateMessage();
        }

        private double snappedValue() {
            double raw = min + this.value * (max - min);
            if (step > 0.0) {
                raw = Math.round(raw / step) * step;
            }
            return Mth.clamp(raw, min, max);
        }

        @Override
        protected void updateMessage() {
            double v = snappedValue();
            String fmt = step < 0.1 ? String.format(Locale.ROOT, "%.2f", v) : String.format(Locale.ROOT, "%.1f", v);
            this.setMessage(Component.literal(label + ": " + fmt + unit));
        }

        @Override
        protected void applyValue() {
            cfg.set(snappedValue());
            try { spec.getClass().getMethod("save").invoke(spec); } catch (Throwable ignored) {}
        }
    }

    private void addToggle(int x, int y, int w, int h, String label, ForgeConfigSpec.BooleanValue cfg,
                           ForgeConfigSpec spec, String tooltipText) {
        CycleButton<Boolean> btn = this.addRenderableWidget(
            CycleButton.onOffBuilder(cfg.get())
                .create(x, y, w, h, Component.literal(label), (b, val) -> {
                    cfg.set(val);
                    spec.save();
                })
        );
        if (tooltipText != null && !tooltipText.isEmpty()) {
            btn.setTooltip(Tooltip.create(Component.literal(tooltipText)));
            btn.setTooltipDelay(0);
        }
    }

    @Override
    public void onClose() {
        TweaksConfig.SPEC.save();
        TweaksCommonConfig.SPEC.save();
        try {
            TacZAdditionsConfig.CLIENT_SPEC.save();
        } catch (Throwable ignored) {
        }
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 8, 0xFFFFFF);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
}
