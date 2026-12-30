import Rand, { PRNG } from 'rand-seed';
import htmx from 'htmx.org';

// TODO: Refactor this to Golang
const frequency = 0.0025;
const frequencyAmplitude = 0.001;
const frequencyFuzziness = 0.01;
const amplitude = 300;
const phaseFuzziness = 0.15;
const pointsAmplitude = 5;
const yOffset = 300;
const offsetAmplitude = 15;

/**
* Randomly generates a paralax wave background using SVG
*
* @param {number} xScaleFactor - How many times the current window width should the wave span
* @param {number} yScaleFactor - How many times the current window height should the wave span
*/
async function generateBackground(xScaleFactor = 4, yScaleFactor = 4) {
    await new Promise((resolve) => setTimeout(resolve, 0));

    const background = htmx.find("#background");
    const backgroundEnd = htmx.find("#background-end");
    if (!background || !backgroundEnd) {
        console.error("Background element not found");
        return;
    }

    backgroundEnd.classList.add("loading");

    const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
    const bottomSvg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
    const bottomSvgHeight = 300;
    width = window.innerWidth * xScaleFactor;
    height = document.body.scrollHeight * yScaleFactor;

    svg.setAttribute("preserveAspectRatio", "none");
    svg.setAttribute("width", width);
    svg.setAttribute("height", height);

    bottomSvg.setAttribute("preserveAspectRatio", "none");
    bottomSvg.setAttribute("width", width);
    bottomSvg.setAttribute("height", bottomSvgHeight);

    background.appendChild(svg);
    backgroundEnd.appendChild(bottomSvg);

    const rootStyles = getComputedStyle(document.documentElement);
    const hexColorValue = rootStyles.getPropertyValue('--color-bg-dark-1').trim();
    const rgbColorValue = hexToRgb(hexColorValue);
    const hslColorValue = rgbToHsl(rgbColorValue);

    const points = Math.min(100, 0.01 * window.innerWidth);
    const layers = Math.round(height / yOffset);

    let backgroundLayers = 0;
    for (; backgroundLayers < layers-1; backgroundLayers++) {
        svg.appendChild(generateWave(width,
            height,
            xScaleFactor,
            yOffset * (backgroundLayers + 1.5) + rand.next() * offsetAmplitude,
            frequency + rand.next() * frequencyAmplitude,
            frequencyFuzziness,
            amplitude,
            backgroundLayers * Math.PI + rand.next(),
            phaseFuzziness,
            points + points * rand.next() * pointsAmplitude,
            backgroundLayers * 2,
            hslColorValue
        ));
    }

    for (let i = 0; i < 3; i++) {
        bottomSvg.appendChild(generateWave(width,
            height,
            xScaleFactor,
            yOffset * i * 0.1 + rand.next() * offsetAmplitude + amplitude / 4,
            frequency + rand.next() * frequencyAmplitude,
            frequencyFuzziness,
            amplitude / 4,
            i * Math.PI + rand.next(),
            phaseFuzziness,
            points + points * rand.next() * pointsAmplitude,
            backgroundLayers + i * 2,
            hslColorValue
        ));
    }

    backgroundEnd.classList.remove("loading");
}

function generateWave(width, height, xScaleFactor, yOffset, frequency, frequencyFuzziness, amplitude, phase, phaseFuzziness, points, fillValue, hslColorValue) {
    const path = document.createElementNS("http://www.w3.org/2000/svg", "path");
    const scaledPoints = (points - 1) * xScaleFactor;

    let pathData = `M 0 ${height + yOffset}`;
    for (let i = 0; i <= width; i += window.innerWidth / scaledPoints) {
        const aggFrequency = i * xScaleFactor * frequency + rand.next() * frequencyFuzziness;
        const aggPhase = phase + rand.next() * phaseFuzziness;
        const waveHeight = Math.sin(aggFrequency + aggPhase) + Math.sin(aggFrequency * 4 + aggPhase) / 8;
        const y = waveHeight * amplitude + yOffset;

        pathData += ` L ${Math.round(i)} ${Math.round(y)}`;
    }
    pathData += ` L ${width} ${height + yOffset} Z`;

    path.setAttribute("d", pathData);
    path.setAttribute("fill", `hsl(${Math.sin(fillValue / 100.0) * 30 + hslColorValue.h + rand.next() * 15}, 
                                   ${Math.cos(fillValue / 40.0) * 5 + hslColorValue.s + rand.next() * 10}%,
                                   ${Math.sin(fillValue / 30.0) * 5 + hslColorValue.l + rand.next() * 10}%)`);

    return path;
}

function recalculateBackground() {
    const background = htmx.find("#background");
    const backgroundEnd = htmx.find("#background-end");
    
    console.log(width, height, window.innerWidth, document.body.scrollHeight);
    console.log(background);
    console.log(backgroundEnd);
    if (background) {
        console.log("Recalculating background...");
        if (width < window.innerWidth || height < document.body.scrollHeight) {
            console.log("Regenerating background...");
            rand = new Rand(String(seed));

            backgroundEnd.classList.add("loading");

            background.innerHTML = "";
            backgroundEnd.innerHTML = "";
            generateBackground(xScaleFactor,yScaleFactor);
        }
    }
}

/**
 * Convert a hex color string to an { r, g, b } object.
 */
function hexToRgb(hex) {
    // Remove leading hash if present
    hex = hex.replace(/^#/, '');
  
    // For short-codes like #333, expand them to #333333
    if (hex.length === 3) {
      hex = hex.split('')
               .map(char => char + char)
               .join('');
    }
  
    const r = parseInt(hex.substring(0, 2), 16);
    const g = parseInt(hex.substring(2, 4), 16);
    const b = parseInt(hex.substring(4, 6), 16);
  
    return { r, g, b };
}

/**
 * Convert an { r, g, b } object to an { h, s, l } object.
 */
function rgbToHsl({ r, g, b }) {
    r /= 255;
    g /= 255;
    b /= 255;
  
    const max = Math.max(r, g, b);
    const min = Math.min(r, g, b);
  
    let h, s;
    const l = (max + min) / 2;
    const d = max - min;
  
    if (d === 0) {
      // No saturation
      h = 0;
      s = 0;
    } else {
      s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
  
      switch (max) {
        case r:
          h = (g - b) / d + (g < b ? 6 : 0);
          break;
        case g:
          h = (b - r) / d + 2;
          break;
        case b:
          h = (r - g) / d + 4;
          break;
      }
  
      h *= 60;
    }
  
    return {
      h: Math.round(h),
      s: Math.round(s * 100),
      l: Math.round(l * 100)
    };
}

const xScaleFactor = 2;
const yScaleFactor = 2;
let width = window.innerWidth * xScaleFactor;
let height = document.body.scrollHeight * yScaleFactor;
const seed = Math.random() * 1000000;
let rand = new Rand(String(seed));

generateBackground(xScaleFactor,yScaleFactor);

window.addEventListener("resize", () => {
    recalculateBackground();
});

document.body.addEventListener("htmx:afterSettle", () => {    
    recalculateBackground();
});
