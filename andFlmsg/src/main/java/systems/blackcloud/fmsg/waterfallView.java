/*
 * waterfallView.java
 *
 * Copyright (C) 2011 John Douyere (VK2ETA)
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package systems.blackcloud.fmsg;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.content.res.ResourcesCompat;

import java.util.Arrays;

public class waterfallView extends AppCompatImageView {
    private int xDim = 0;
    private final int yDim = 100;
    private int[] Buffer;
    private final double audiofactor = -2.0;
    public double maxvalue = 11.0;
    private int start;
    private int end;

    private Bitmap wfBitmap = null;
    private final Rect srcRect = new Rect();
    private final Rect dstRect = new Rect();
    private final Path markerPath = new Path();

    private Paint framePaint;
    private Paint gridPaint;
    private Paint textPaint;
    private Paint accentPaint;
    private String activeScheme = "";

    public waterfallView(Context context) {
        super(context);
        init(context);
    }

    public waterfallView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(context);
    }

    public waterfallView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        // Fixed 500Hz - 3000Hz range
        start = (int) (500.0 * 2048.0 / Modem.RSID_SAMPLE_RATE);
        end = 1 + (int) (3000.0 * 2048.0 / Modem.RSID_SAMPLE_RATE);
        xDim = end - start;
        Buffer = new int[xDim * yDim];

        if (AndFlmsg.mysp != null) {
            maxvalue = AndFlmsg.mysp.getFloat("WFMAXVALUE", 11.0f);
        }

        float density = context.getResources().getDisplayMetrics().density;

        framePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        framePaint.setStyle(Paint.Style.STROKE);
        framePaint.setStrokeWidth(Math.max(1f, density));

        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(1f);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setTextSize(10f * density);
        try {
            Typeface mono = ResourcesCompat.getFont(context, R.font.geist_mono);
            if (mono != null) {
                textPaint.setTypeface(mono);
            } else {
                textPaint.setTypeface(Typeface.MONOSPACE);
            }
        } catch (Throwable ignored) {
            textPaint.setTypeface(Typeface.MONOSPACE);
        }

        accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        accentPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        accentPaint.setStrokeWidth(Math.max(1.5f, 1.3f * density));

        syncThemeColors(context);
    }

    public void syncThemeColors(Context context) {
        String scheme = FmsgTheme.getCurrentScheme(context);
        int ground = FmsgTheme.resolveColor(context, R.attr.fmsgGround, 0xFF000000);
        int lineStrong = FmsgTheme.resolveColor(context, R.attr.fmsgLineStrong, 0xFF888888);
        int line = FmsgTheme.resolveColor(context, R.attr.fmsgLine, 0xFF333333);
        int muted = FmsgTheme.resolveColor(context, R.attr.fmsgMuted, 0xFFAAAAAA);
        int accent = FmsgTheme.resolveColor(context, R.attr.fmsgAccent, 0xFFFF7A66);

        framePaint.setColor(lineStrong);
        gridPaint.setColor(line);
        textPaint.setColor(muted);
        accentPaint.setColor(accent);

        if (!scheme.equals(activeScheme) && Buffer != null) {
            Arrays.fill(Buffer, ground);
            activeScheme = scheme;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Context ctx = getContext();
        syncThemeColors(ctx);

        int viewW = getWidth();
        int viewH = getHeight();
        if (viewW <= 16 || viewH <= 24 || xDim <= 0) {
            return;
        }

        float density = ctx.getResources().getDisplayMetrics().density;
        int padH = Math.round(6f * density);
        int topMarkerH = Math.round(9f * density);
        int bottomScaleH = Math.round(18f * density);

        int wfLeft = padH;
        int wfRight = viewW - padH;
        int wfTop = topMarkerH;
        int wfBottom = Math.max(wfTop + 20, viewH - bottomScaleH);
        int wfWidth = wfRight - wfLeft;

        if (Modem.newAmplReady) {
            System.arraycopy(Buffer, 0, Buffer, 2 * xDim, xDim * (yDim - 2));
            int j = -1;
            for (int i = start; i < end; i++) {
                double amplitude = Math.log(Modem.WaterfallAmpl[i]) + audiofactor;
                double norm = (maxvalue > 0.0) ? (amplitude / maxvalue) : 0.0;
                Buffer[++j] = FmsgTheme.computeWaterfallPixel(activeScheme, norm);
            }
            System.arraycopy(Buffer, 0, Buffer, xDim, xDim);
            Modem.newAmplReady = false;
        }

        if (wfBitmap == null || wfBitmap.getWidth() != xDim || wfBitmap.getHeight() != yDim) {
            wfBitmap = Bitmap.createBitmap(xDim, yDim, Bitmap.Config.ARGB_8888);
        }
        wfBitmap.setPixels(Buffer, 0, xDim, 0, 0, xDim, yDim);

        srcRect.set(0, 0, xDim, yDim);
        dstRect.set(wfLeft, wfTop, wfRight, wfBottom);
        canvas.drawBitmap(wfBitmap, srcRect, dstRect, null);
        canvas.drawRect(wfLeft, wfTop, wfRight, wfBottom, framePaint);

        // Frequency ticks & subtle vertical guides: 500 .. 3000 Hz
        int[] freqs = {500, 1000, 1500, 2000, 2500, 3000};
        float tickLen = 4f * density;
        float textY = wfBottom + 14f * density;

        for (int k = 0; k < freqs.length; k++) {
            float ratio = (freqs[k] - 500f) / 2500f;
            float x = wfLeft + ratio * wfWidth;
            if (k > 0 && k < freqs.length - 1) {
                canvas.drawLine(x, wfTop, x, wfBottom, gridPaint);
            }
            canvas.drawLine(x, wfBottom, x, wfBottom + tickLen, framePaint);

            String label = Integer.toString(freqs[k]);
            float tw = textPaint.measureText(label);
            float tx;
            if (k == 0) {
                tx = wfLeft;
            } else if (k == freqs.length - 1) {
                tx = wfRight - tw;
            } else {
                tx = x - tw * 0.5f;
            }
            canvas.drawText(label, tx, textY, textPaint);
        }

        // Center listening frequency marker (Triangle + hairline cursor)
        float freqClamped = (float) Math.max(500.0, Math.min(3000.0, Modem.frequency));
        float cx = wfLeft + ((freqClamped - 500f) / 2500f) * wfWidth;
        float triHalf = 4.5f * density;
        markerPath.reset();
        markerPath.moveTo(cx - triHalf, 1f * density);
        markerPath.lineTo(cx + triHalf, 1f * density);
        markerPath.lineTo(cx, wfTop - 1f * density);
        markerPath.close();
        canvas.drawPath(markerPath, accentPaint);
        canvas.drawLine(cx, wfTop, cx, wfBottom, accentPaint);
    }
}
