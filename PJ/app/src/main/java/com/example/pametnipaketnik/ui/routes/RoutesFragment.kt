package com.example.pametnipaketnik.ui.routes

import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.*
import android.widget.*
import androidx.core.widget.doAfterTextChanged
import androidx.core.view.doOnLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource

class RoutesFragment : Fragment() {
    private lateinit var model: RoutesViewModel
    private var mapView: MapView? = null
    private var map: MapLibreMap? = null
    private var latest = RouteState()
    private lateinit var adapter: StopsAdapter
    private lateinit var status: TextView
    private lateinit var count: TextView
    private lateinit var totals: TextView
    private lateinit var order: TextView
    private lateinit var run: Button
    private lateinit var cancel: Button
    private lateinit var progress: ProgressBar
    private var config: LinearLayout? = null
    private var edit: Button? = null
    private var scrollView: ScrollView? = null
    private var shownResult: RouteState? = null

    private fun surfaceColor(): Int = com.google.android.material.color.MaterialColors.getColor(
        requireContext(), com.google.android.material.R.attr.colorSurface, Color.WHITE)

    private fun routeButton(): com.google.android.material.button.MaterialButton =
        com.google.android.material.button.MaterialButton(requireContext()).apply {
            isAllCaps = false
            textSize = 15f
            cornerRadius = (12 * resources.displayMetrics.density).toInt()
            minHeight = (48 * resources.displayMetrics.density).toInt()
            insetTop = (6 * resources.displayMetrics.density).toInt()
            insetBottom = (6 * resources.displayMetrics.density).toInt()
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        saved: Bundle?,
    ): View {
        model = ViewModelProvider(this)[RoutesViewModel::class.java]
        MapLibre.getInstance(requireContext())
        org.maplibre.android.module.http.HttpRequestUtil.setOkHttpClient(
            okhttp3.OkHttpClient.Builder()
                .addInterceptor { chain ->
                    chain.proceed(
                        chain
                            .request()
                            .newBuilder()
                            .header(
                                "User-Agent",
                                "DeltaForce-PametniPaketnik/1.0 (+https://github.com/TomiCigulaa/pametni-paketnik)",
                            )
                            .build()
                    )
                }
                .build()
        )
        val root =
            LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 8, 16, 8)
            }
        val scroll = ScrollView(requireContext())
        scrollView = scroll
        val column = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(column)
        root.addView(scroll, LinearLayout.LayoutParams(-1, -1))
        fun label(text: String) =
            TextView(requireContext()).apply {
                this.text = text
                setPadding(0, 8, 0, 8)
                column.addView(this)
            }
        label("Načrtovanje poti").apply {
            textSize = 24f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        label("Izberi paketnike in način iskanja poti.").apply {
            textSize = 14f
            setTextColor(com.google.android.material.color.MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface))
        }
        val form = LinearLayout(requireContext()).apply { orientation = LinearLayout.VERTICAL }
        config = form
        column.addView(form)
        form.addView(TextView(requireContext()).apply {
            text = "Cilj poti"
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 20, 0, 6)
        })
        val target = RadioGroup(requireContext()).apply {
            orientation = RadioGroup.VERTICAL
            setPadding(12, 4, 12, 4)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(surfaceColor())
                cornerRadius = 16 * resources.displayMetrics.density
            }
        }
        val shortest = RadioButton(requireContext()).apply {
            id = View.generateViewId()
            text = "Najkrajša pot"
            textSize = 16f
            setPadding(4, 8, 4, 8)
        }
        val fastest = RadioButton(requireContext()).apply {
            id = View.generateViewId()
            text = "Najhitrejša pot"
            textSize = 16f
            setPadding(4, 8, 4, 8)
        }
        target.addView(shortest, RadioGroup.LayoutParams(-1, -2))
        target.addView(fastest, RadioGroup.LayoutParams(-1, -2))
        target.check(if (model.time) fastest.id else shortest.id)
        target.setOnCheckedChangeListener { _, checkedId -> model.time = checkedId == fastest.id }
        form.addView(target)
        val advancedButton = routeButton().apply {
            text = if (model.advancedExpanded) "Skrij napredne nastavitve ▲" else "Napredne nastavitve ▼"
            contentDescription = "Napredne nastavitve"
        }
        form.addView(advancedButton)
        val advanced = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 8, 16, 12)
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(surfaceColor())
                cornerRadius = 16 * resources.displayMetrics.density
            }
            visibility = if (model.advancedExpanded) View.VISIBLE else View.GONE
        }
        form.addView(advanced)
        advanced.addView(TextView(requireContext()).apply {
            text = "Iskanje po seznamu"
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        val search = EditText(requireContext()).apply {
            hint = "Poišči kraj ali naslov"
            setSingleLine(true)
            setText(model.query)
            contentDescription = hint
        }
        advanced.addView(search)
        advanced.addView(TextView(requireContext()).apply {
            text = "Izberi kraj ali naslov"
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 20, 0, 4)
        })
        count = TextView(requireContext()).apply {
            setTextColor(com.google.android.material.color.MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface))
            setPadding(0, 0, 0, 4)
        }
        advanced.addView(count)
        val actions = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL }
        advanced.addView(actions)
        fun action(title: String, fn: () -> Unit) {
            actions.addView(
                routeButton().apply {
                    text = title
                    setOnClickListener { fn() }
                },
                LinearLayout.LayoutParams(0, -2, 1f),
            )
        }
        action("Izberi vse") {
            model.data?.let { model.selected.addAll(it.stops.indices) }
            refresh()
        }
        action("Počisti") {
            model.selected.clear()
            refresh()
        }
        adapter = StopsAdapter()
        val list = RecyclerView(requireContext()).apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@RoutesFragment.adapter
            isNestedScrollingEnabled = false
        }
        advanced.addView(list, LinearLayout.LayoutParams(-1, (240 * resources.displayMetrics.density).toInt()))
        advancedButton.setOnClickListener {
            model.advancedExpanded = !model.advancedExpanded
            advanced.visibility = if (model.advancedExpanded) View.VISIBLE else View.GONE
            advancedButton.text = if (model.advancedExpanded) "Skrij napredne nastavitve ▲" else "Napredne nastavitve ▼"
            if (!model.advancedExpanded) {
                model.query = ""
                search.setText("")
            }
        }
        search.doAfterTextChanged {
            model.query = it.toString()
            refresh()
        }
        fun field(title: String, value: String, decimal: Boolean, set: (String) -> Unit) {
            advanced.addView(TextView(requireContext()).apply {
                text = title
                textSize = 14f
                setPadding(0, 12, 0, 0)
            })
            advanced.addView(EditText(requireContext()).apply {
                contentDescription = title
                setSingleLine(true)
                inputType = InputType.TYPE_CLASS_NUMBER or
                    (if (decimal) InputType.TYPE_NUMBER_FLAG_DECIMAL else 0)
                setText(value)
                doAfterTextChanged { set(it.toString()) }
            })
        }
        field("Velikost populacije", model.population, false) { model.population = it }
        field("Verjetnost križanja (0–1)", model.crossover, true) { model.crossover = it }
        field("Verjetnost mutacije (0–1)", model.mutation, true) { model.mutation = it }
        field("Največ ovrednotenj", model.budget, false) { model.budget = it }
        edit =
            routeButton().apply {
                text = "Spremeni izbor in nastavitve"
                setOnClickListener {
                    config?.visibility = View.VISIBLE
                    run.visibility = View.VISIBLE
                    scrollView?.smoothScrollTo(0, 0)
                }
            }
        column.addView(edit)
        run =
            routeButton().apply {
                text = "Izračunaj pot"
                setOnClickListener { model.run() }
            }
        column.addView(run)
        cancel =
            routeButton().apply {
                text = "Prekliči"
                setOnClickListener { model.cancel() }
            }
        column.addView(cancel)
        progress = ProgressBar(requireContext())
        column.addView(progress)
        status = label("")
        totals = label("")
        totals.textSize = 20f
        label("© OpenStreetMap contributors · ODbL").textSize = 12f
        mapView =
            MapView(requireContext()).also { mv ->
                column.addView(
                    mv,
                    LinearLayout.LayoutParams(-1, (400 * resources.displayMetrics.density).toInt()),
                )
                mv.onCreate(saved)
                mv.setOnTouchListener { v, event ->
                    v.parent.requestDisallowInterceptTouchEvent(
                        event.actionMasked != MotionEvent.ACTION_UP &&
                            event.actionMasked != MotionEvent.ACTION_CANCEL
                    )
                    false
                }
                mv.getMapAsync { ready ->
                    map = ready
                    val style =
                        """{"version":8,"sources":{"osm":{"type":"raster","tiles":["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],"tileSize":256,"attribution":"© OpenStreetMap contributors"}},"layers":[{"id":"osm","type":"raster","source":"osm"}]}"""
                    ready.setStyle(Style.Builder().fromJson(style)) { draw(latest) }
                    // Slovenia with a comfortable border for panning near the national boundary.
                    val region = LatLngBounds.Builder()
                        .include(LatLng(45.335, 13.29))
                        .include(LatLng(46.965, 16.7))
                        .build()
                    ready.setLatLngBoundsForCameraTarget(region)
                    mv.doOnLayout {
                        val overview = ready.getCameraForLatLngBounds(region)
                        if (overview != null) {
                            ready.setMinZoomPreference(overview.zoom)
                            ready.moveCamera(CameraUpdateFactory.newCameraPosition(overview))
                            draw(latest)
                        }
                    }
                }
            }
        order = label("")
        label(
            "Cestni podatki © OpenStreetMap contributors · ODbL\nČas predstavlja oceno vožnje brez postankov in sprotnih prometnih razmer."
        )
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        model.state.observe(viewLifecycleOwner) { s ->
            latest = s
            status.text = s.message
            run.isEnabled = !s.running && model.data != null
            config?.visibility = if (s.running || s.completed) View.GONE else View.VISIBLE
            run.visibility = if (s.completed) View.GONE else View.VISIBLE
            edit?.visibility = if (s.completed) View.VISIBLE else View.GONE
            cancel.visibility = if (s.running) View.VISIBLE else View.GONE
            progress.visibility = if (s.running) View.VISIBLE else View.GONE
            totals.text =
                if (s.completed)
                    "%.1f km · %d h %02d min"
                        .format(
                            s.metres / 1000,
                            (s.seconds / 3600).toInt(),
                            ((s.seconds % 3600) / 60).toInt(),
                        )
                else if (s.running) "Predogled trenutnega vrstnega reda" else ""
            order.text =
                if (s.completed)
                    s.path
                        .mapIndexed { i, id ->
                            "${i+1}. ${model.data!!.stops[id].city} · ${model.data!!.stops[id].address}"
                        }
                        .joinToString("\n") + "\nVrnitev na začetno lokacijo."
                else ""
            refresh()
            draw(s)
            if (s.completed && shownResult !== s) {
                shownResult = s
                scrollView?.post { scrollView?.smoothScrollTo(0, 0) }
            }
        }
    }

    private fun refresh() {
        if (!::adapter.isInitialized) return
        adapter.notifyDataSetChanged()
        count.text = "Izbranih ${model.selected.size} / ${model.data?.stops?.size?:0}"
    }

    private fun draw(s: RouteState) {
        val m = map ?: return
        val data = model.data ?: return
        if (s.path.isEmpty()) return
        val style = m.style ?: return
        if (!style.isFullyLoaded) return
        val stops = s.path.map { data.stops[it] }
        val line =
            if (s.completed) s.points else (stops + stops.first()).map { Pair(it.lat, it.lon) }
        val coordinates =
            JSONArray().apply { line.forEach { put(JSONArray().put(it.second).put(it.first)) } }
        val geometry = JSONObject().put("type", "LineString").put("coordinates", coordinates)
        val lineData =
            JSONObject()
                .put("type", "Feature")
                .put("properties", JSONObject())
                .put("geometry", geometry)
                .toString()
        val routeSource = style.getSourceAs<GeoJsonSource>("route")
        if (routeSource == null) {
            style.addSource(GeoJsonSource("route", lineData))
            style.addLayer(
                LineLayer("route-line", "route")
                    .withProperties(lineColor(Color.rgb(21, 101, 192)), lineWidth(3f))
            )
        } else routeSource.setGeoJson(lineData)
        style
            .getLayerAs<LineLayer>("route-line")
            ?.setProperties(lineColor(if (s.completed) Color.rgb(21, 101, 192) else Color.GRAY))
        val features = JSONArray()
        stops.forEachIndexed { i, p ->
            val key = "stop-$i"
            if (style.getImage(key) == null) {
                val bitmap =
                    android.graphics.Bitmap.createBitmap(
                        64,
                        64,
                        android.graphics.Bitmap.Config.ARGB_8888,
                    )
                val canvas = android.graphics.Canvas(bitmap)
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                paint.color = if (i == 0) Color.rgb(0, 120, 70) else Color.rgb(21, 101, 192)
                canvas.drawCircle(32f, 32f, 29f, paint)
                paint.color = Color.WHITE
                paint.textSize = 25f
                paint.textAlign = android.graphics.Paint.Align.CENTER
                canvas.drawText("${i+1}", 32f, 41f, paint)
                style.addImage(key, bitmap)
            }
            features.put(
                JSONObject()
                    .put("type", "Feature")
                    .put("properties", JSONObject().put("icon", key))
                    .put(
                        "geometry",
                        JSONObject()
                            .put("type", "Point")
                            .put("coordinates", JSONArray().put(p.lon).put(p.lat)),
                    )
            )
        }
        val stopData =
            JSONObject().put("type", "FeatureCollection").put("features", features).toString()
        val stopSource = style.getSourceAs<GeoJsonSource>("stops")
        if (stopSource == null) {
            style.addSource(GeoJsonSource("stops", stopData))
            style.addLayer(
                SymbolLayer("stop-labels", "stops")
                    .withProperties(
                        iconImage(Expression.get("icon")),
                        iconSize(0.65f),
                        iconAllowOverlap(true),
                        iconIgnorePlacement(true),
                    )
            )
        } else stopSource.setGeoJson(stopData)
        if (s.completed)
            m.animateCamera(
                CameraUpdateFactory.newLatLngBounds(
                    LatLngBounds.Builder().includes(stops.map { LatLng(it.lat, it.lon) }).build(),
                    40,
                )
            )
    }

    private inner class StopsAdapter : RecyclerView.Adapter<StopsAdapter.Holder>() {
        inner class Holder(val check: CheckBox) : RecyclerView.ViewHolder(check)

        private fun visible() =
            model.data?.stops?.indices?.filter { i ->
                val s = model.data!!.stops[i]
                "${s.city} ${s.address}".contains(model.query, true)
            } ?: emptyList()

        override fun getItemCount() = visible().size

        override fun onCreateViewHolder(parent: ViewGroup, type: Int) =
            Holder(
                CheckBox(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(-1, -2)
                    minHeight = 64
                }
            )

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val id = visible()[position]
            val s = model.data!!.stops[id]
            holder.check.setOnCheckedChangeListener(null)
            holder.check.text = "${s.city}\n${s.address}"
            holder.check.isChecked = id in model.selected
            holder.check.setOnCheckedChangeListener { _, checked ->
                if (checked) model.selected.add(id) else model.selected.remove(id)
                count.text = "Izbranih ${model.selected.size} / ${model.data!!.stops.size}"
            }
        }
    }

    override fun onStart() {
        super.onStart()
        mapView?.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView?.onResume()
    }

    override fun onPause() {
        mapView?.onPause()
        super.onPause()
    }

    override fun onStop() {
        mapView?.onStop()
        super.onStop()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView?.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView?.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        mapView?.onDestroy()
        mapView = null
        map = null
        config = null
        edit = null
        scrollView = null
        shownResult = null
        super.onDestroyView()
    }
}
